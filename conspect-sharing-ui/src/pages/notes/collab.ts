/**
 * Bendras konspekto redagavimas realiu laiku (PA9, 8FR).
 * Klientas vienu metu siunčia ne daugiau kaip vieną pakeitimą; serveris jį suderina su kitų
 * dalyvių pakeitimais (operacijų transformacija) ir grąžina patvirtintą būseną.
 */
export interface TextOp { start: number; del: number; ins: string }

export function diff(before: string, after: string): TextOp {
  let prefix = 0;
  const max = Math.min(before.length, after.length);
  while (prefix < max && before.charCodeAt(prefix) === after.charCodeAt(prefix)) prefix++;
  let suffix = 0;
  while (suffix < max - prefix
    && before.charCodeAt(before.length - 1 - suffix) === after.charCodeAt(after.length - 1 - suffix)) suffix++;
  return { start: prefix, del: before.length - prefix - suffix, ins: after.substring(prefix, after.length - suffix) };
}

const isNoop = (op: TextOp) => op.del === 0 && op.ins.length === 0;

export function apply(op: TextOp, text: string): string {
  const s = Math.min(op.start, text.length);
  const e = Math.min(s + op.del, text.length);
  return text.substring(0, s) + op.ins + text.substring(e);
}

/** Tokia pat transformacija kaip serverio {@code TextOp.transformAgainst}. */
export function transform(op: TextOp, applied: TextOp): TextOp {
  const aStart = op.start, aEnd = op.start + op.del;
  const bStart = applied.start, bEnd = applied.start + applied.del;
  const bIns = applied.ins.length, delta = bIns - applied.del;
  if (aStart >= bEnd) return { start: aStart + delta, del: op.del, ins: op.ins };
  if (aEnd <= bStart) return op;
  if (aStart < bStart) return { start: aStart, del: bStart - aStart, ins: op.ins };
  return { start: bStart + bIns, del: Math.max(0, aEnd - bEnd), ins: op.ins };
}

function movePos(pos: number, op: TextOp): number {
  if (pos <= op.start) return pos;
  if (pos >= op.start + op.del) return pos + op.ins.length - op.del;
  return op.start + op.ins.length;
}

export type CollabStatus = 'connecting' | 'saving' | 'saved' | 'offline' | 'revoked' | 'error';

interface Callbacks {
  status: (status: CollabStatus, message?: string) => void;
  presence: (users: string[]) => void;
}

export class CollabClient {
  private confirmed: string;
  private revision: number;
  private inflight: { seq: number; expected: string } | null = null;
  private seq = 0;
  private ws: WebSocket | null = null;
  private revoked = false;
  private closed = false;
  private everConnected = false;
  private reconnectTimer: number | undefined;

  constructor(private noteId: string, private area: HTMLTextAreaElement, private cb: Callbacks) {
    this.confirmed = area.value;
    this.revision = 0;
    area.disabled = true;
    area.addEventListener('input', this.onInput);
    this.connect();
  }

  dispose() {
    this.closed = true;
    window.clearTimeout(this.reconnectTimer);
    this.area.removeEventListener('input', this.onInput);
    this.ws?.close();
  }

  private onInput = () => {
    this.refreshStatus();
    this.flush();
  };

  private connect() {
    const scheme = location.protocol === 'https:' ? 'wss' : 'ws';
    const ws = new WebSocket(`${scheme}://${location.host}/ws/notes/${this.noteId}`);
    this.ws = ws;
    ws.onmessage = (event) => this.onMessage(JSON.parse(event.data));
    ws.onclose = (event) => {
      this.inflight = null;
      if (this.closed) return;
      if (this.revoked || event.code === 4003 || event.code === 1008) {
        this.onRevoked();
        return;
      }
      this.cb.status('offline');
      this.reconnectTimer = window.setTimeout(() => this.connect(), 2000);
    };
  }

  private refreshStatus() {
    if (this.revoked || !this.ws || this.ws.readyState !== WebSocket.OPEN) return;
    this.cb.status(this.inflight || this.area.value !== this.confirmed ? 'saving' : 'saved');
  }

  private replaceText(next: string) {
    const area = this.area;
    if (next === area.value) return;
    const change = diff(area.value, next);
    const { selectionStart, selectionEnd } = area;
    const focused = document.activeElement === area;
    area.value = next;
    if (focused) area.setSelectionRange(movePos(selectionStart, change), movePos(selectionEnd, change));
  }

  /** Vietiniai neišsiųsti pakeitimai perkeliami ant naujos serverio būsenos. */
  private rebase(base: string, serverText: string) {
    const local = diff(base, this.area.value);
    const remote = diff(base, serverText);
    this.replaceText(isNoop(local) ? serverText : apply(transform(local, remote), serverText));
  }

  private flush() {
    if (this.inflight || this.revoked || !this.ws || this.ws.readyState !== WebSocket.OPEN) return;
    const current = this.area.value;
    if (current === this.confirmed) {
      this.refreshStatus();
      return;
    }
    const op = diff(this.confirmed, current);
    this.inflight = { seq: ++this.seq, expected: current };
    this.ws.send(JSON.stringify({ type: 'op', base: this.revision, start: op.start, del: op.del, ins: op.ins, seq: this.inflight.seq }));
    this.refreshStatus();
  }

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  private onMessage(msg: any) {
    switch (msg.type) {
      case 'init':
        if (!this.everConnected) this.replaceText(msg.content);
        else this.rebase(this.confirmed, msg.content);
        this.everConnected = true;
        this.confirmed = msg.content;
        this.revision = msg.revision;
        this.inflight = null;
        this.area.disabled = false;
        this.flush();
        this.refreshStatus();
        break;
      case 'ack':
        if (!this.inflight || msg.seq !== this.inflight.seq) break;
        this.rebase(this.inflight.expected, msg.content);
        this.confirmed = msg.content;
        this.revision = msg.revision;
        this.inflight = null;
        this.flush();
        this.refreshStatus();
        break;
      case 'remote':
        if (msg.revision <= this.revision || this.inflight) break; // patvirtinimas atneš naujausią būseną
        this.rebase(this.confirmed, msg.content);
        this.confirmed = msg.content;
        this.revision = msg.revision;
        this.flush();
        this.refreshStatus();
        break;
      case 'resync':
        this.rebase(this.confirmed, msg.content);
        this.confirmed = msg.content;
        this.revision = msg.revision;
        this.inflight = null;
        this.flush();
        break;
      case 'presence':
        this.cb.presence(msg.users ?? []);
        break;
      case 'revoked':
        this.onRevoked();
        break;
      case 'error':
        this.cb.status('error', msg.message);
        break;
    }
  }

  private onRevoked() {
    this.revoked = true;
    this.area.disabled = true;
    this.cb.status('revoked');
    this.ws?.close();
  }
}
