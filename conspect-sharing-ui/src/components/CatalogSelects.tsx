import { useState } from 'react';
import { Box } from '@mui/material';
import type { CatalogItem, CatalogTree, UUID } from '../types';
import SelectField from './SelectField';

export interface CatalogValue {
  universityId?: UUID | null; programId?: UUID | null; subjectId?: UUID | null; topicId?: UUID | null; typeId?: UUID | null;
}

const LEVELS = ['universityId', 'programId', 'subjectId', 'topicId'] as const;
type Level = (typeof LEVELS)[number];

/**
 * Pakopiniai studijų klasifikacijos pasirinkimai: universitetas → programa → dalykas → tema, plius tipas.
 * Laukai turi „name“, todėl reikšmes paima FormData.
 */
export default function CatalogSelects({ tree, initial, emptyLabel, columns = 2 }: {
  tree: CatalogTree; initial?: CatalogValue; emptyLabel: string; columns?: number;
}) {
  const [value, setValue] = useState<Record<Level | 'typeId', string>>({
    universityId: initial?.universityId ?? '', programId: initial?.programId ?? '', subjectId: initial?.subjectId ?? '',
    topicId: initial?.topicId ?? '', typeId: initial?.typeId ?? '',
  });

  const items: Record<Level, CatalogItem[]> = {
    universityId: tree.universities, programId: tree.programs, subjectId: tree.subjects, topicId: tree.topics,
  };
  const labels: Record<Level, string> = {
    universityId: 'Universitetas', programId: 'Studijų programa', subjectId: 'Dalykas', topicId: 'Tema',
  };

  const visible = (level: Level) => {
    const index = LEVELS.indexOf(level);
    if (index === 0) return items[level];
    const parent = value[LEVELS[index - 1]];
    return parent ? items[level].filter((i) => i.parentId === parent) : items[level];
  };

  const change = (level: Level, next: string) => {
    setValue((current) => {
      const updated = { ...current, [level]: next };
      // Žemesni lygiai, nebepriklausantys pasirinktam tėvui, išvalomi.
      for (let i = LEVELS.indexOf(level) + 1; i < LEVELS.length; i++) {
        const child = LEVELS[i];
        const parentValue = updated[LEVELS[i - 1]];
        const selected = items[child].find((c) => c.id === updated[child]);
        if (selected && parentValue && selected.parentId !== parentValue) updated[child] = '';
      }
      return updated;
    });
  };

  return (
    <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: `repeat(${columns}, 1fr)` } }}>
      {LEVELS.map((level) => (
        <SelectField key={level} id={level} name={level} label={labels[level]} value={value[level]}
                     onChange={(e) => change(level, e.target.value)}>
          <option value="">{emptyLabel}</option>
          {visible(level).map((i) => <option key={i.id} value={i.id}>{i.name}</option>)}
        </SelectField>
      ))}
      <SelectField id="typeId" name="typeId" label="Medžiagos tipas" value={value.typeId}
                   onChange={(e) => setValue((v) => ({ ...v, typeId: e.target.value }))}>
        <option value="">{emptyLabel}</option>
        {tree.types.map((i) => <option key={i.id} value={i.id}>{i.name}</option>)}
      </SelectField>
    </Box>
  );
}
