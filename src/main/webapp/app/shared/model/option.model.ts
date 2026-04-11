import { ISondage } from 'app/shared/model/sondage.model';

export interface IOption {
  id?: number;
  libelle?: string;
  compteur?: number | null;
  sondage?: ISondage | null;
}

export const defaultValue: Readonly<IOption> = {};
