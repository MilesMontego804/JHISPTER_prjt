import dayjs from 'dayjs';

import { IOrganisateur } from 'app/shared/model/organisateur.model';

export interface ISondage {
  id?: number;
  nom?: string;
  description?: string | null;
  dateCreation?: dayjs.Dayjs | null;
  organisateur?: IOrganisateur | null;
}

export const defaultValue: Readonly<ISondage> = {};
