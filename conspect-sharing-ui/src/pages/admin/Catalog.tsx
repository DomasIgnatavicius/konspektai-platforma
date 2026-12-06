import type { FormEvent } from 'react';
import {
  Box, Button, Card, CardContent, IconButton, List, ListItem, ListItemText, Stack, TextField, Tooltip, Typography,
} from '@mui/material';
import AccountTreeRounded from '@mui/icons-material/AccountTreeRounded';
import DeleteOutlineRounded from '@mui/icons-material/DeleteOutlineRounded';
import EditRounded from '@mui/icons-material/EditRounded';
import { api } from '../../api';
import { PageLoader } from '../../auth';
import { useConfirm } from '../../confirm';
import { useFlash } from '../../flash';
import { tid } from '../../format';
import { errorMessage, useApi } from '../../useApi';
import type { CatalogItem, CatalogTree } from '../../types';
import PageHeader from '../../components/PageHeader';
import SelectField from '../../components/SelectField';

type Kind = 'UNIVERSITY' | 'PROGRAM' | 'SUBJECT' | 'TOPIC' | 'TYPE' | 'GROUP';
const KINDS: { kind: Kind; label: string; key: keyof CatalogTree; parent?: keyof CatalogTree; parentLabel?: string }[] = [
  { kind: 'UNIVERSITY', label: 'Universitetai', key: 'universities' },
  { kind: 'PROGRAM', label: 'Studijų programos', key: 'programs', parent: 'universities', parentLabel: 'Universitetas' },
  { kind: 'SUBJECT', label: 'Dalykai', key: 'subjects', parent: 'programs', parentLabel: 'Studijų programa' },
  { kind: 'TOPIC', label: 'Temos', key: 'topics', parent: 'subjects', parentLabel: 'Dalykas' },
  { kind: 'TYPE', label: 'Medžiagos tipai', key: 'types' },
  { kind: 'GROUP', label: 'Studijų grupės', key: 'groups', parent: 'programs', parentLabel: 'Studijų programa' },
];

export default function Catalog() {
  const { data: tree, reload } = useApi<CatalogTree>('/api/catalog/tree');
  const flash = useFlash();
  const confirm = useConfirm();
  if (!tree) return <PageLoader />;

  const run = async (action: () => Promise<{ message: string }>) => {
    try {
      flash.success((await action()).message);
      await reload();
    } catch (e) {
      flash.error(errorMessage(e));
    }
  };

  const add = (kind: Kind) => (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const form = e.currentTarget;
    const data = new FormData(form);
    run(async () => {
      const result = await api<{ message: string }>(`/api/admin/catalog/${kind}`, {
        body: { name: data.get('name'), parentId: data.get('parentId') || null },
      });
      form.reset();
      return result;
    });
  };

  const rename = async (kind: Kind, item: CatalogItem) => {
    const name = window.prompt('Naujas pavadinimas', item.name);
    if (name && name.trim() !== item.name) {
      run(() => api(`/api/admin/catalog/${kind}/${item.id}`, { method: 'PUT', body: { name } }));
    }
  };

  const remove = async (kind: Kind, item: CatalogItem) => {
    if (await confirm(`Pašalinti „${item.name}“? Naudojamų kategorijų pašalinti negalima.`, { confirmLabel: 'Pašalinti' })) {
      run(() => api(`/api/admin/catalog/${kind}/${item.id}`, { method: 'DELETE' }));
    }
  };

  const nameOf = (key: keyof CatalogTree | undefined, id: string | null) =>
    key && id ? tree[key].find((p) => p.id === id)?.name : undefined;

  return (
    <>
      <PageHeader title="Klasifikatoriai" icon={<AccountTreeRounded />}
                  subtitle="Universitetai, programos, dalykai, temos, medžiagos tipai ir grupės." />
      <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', md: '1fr 1fr', xl: '1fr 1fr 1fr' }, alignItems: 'start' }}>
        {KINDS.map(({ kind, label, key, parent, parentLabel }) => (
          <Card key={kind} component="section" data-kind={kind}>
            <CardContent>
              <Typography variant="h5">{label} <Typography component="span" color="text.secondary">({tree[key].length})</Typography></Typography>
              <List dense sx={{ maxHeight: 280, overflow: 'auto', my: 1, mx: -1 }}>
                {tree[key].map((item) => (
                  <ListItem key={item.id} data-name={item.name}
                            secondaryAction={<Stack direction="row">
                              <Tooltip title="Pervadinti"><IconButton size="small" onClick={() => rename(kind, item)}><EditRounded fontSize="small" /></IconButton></Tooltip>
                              <Tooltip title="Pašalinti"><IconButton size="small" color="error" onClick={() => remove(kind, item)} data-testid="catalog-delete"><DeleteOutlineRounded fontSize="small" /></IconButton></Tooltip>
                            </Stack>}>
                    <ListItemText primary={item.name} secondary={nameOf(parent, item.parentId)} />
                  </ListItem>
                ))}
              </List>
              <Stack component="form" onSubmit={add(kind)} spacing={1.5} sx={{ pt: 1.5 }}>
                {parent && (
                  <SelectField name="parentId" label={parentLabel} testId="catalog-parent" defaultValue="">
                    <option value="">— pasirinkite —</option>
                    {tree[parent].map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
                  </SelectField>
                )}
                <Stack direction="row" spacing={1}>
                  <TextField name="name" placeholder="Naujas įrašas" slotProps={{ htmlInput: tid('catalog-name', { maxLength: 200 }) }} />
                  <Button type="submit" variant="contained" data-testid="catalog-add" sx={{ flexShrink: 0 }}>Pridėti</Button>
                </Stack>
              </Stack>
            </CardContent>
          </Card>
        ))}
      </Box>
    </>
  );
}
