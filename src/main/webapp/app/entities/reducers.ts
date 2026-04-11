import option from 'app/entities/option/option.reducer';
import organisateur from 'app/entities/organisateur/organisateur.reducer';
import sondage from 'app/entities/sondage/sondage.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  organisateur,
  sondage,
  option,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
