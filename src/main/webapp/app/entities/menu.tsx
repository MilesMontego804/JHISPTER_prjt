import React from 'react';
import { Translate } from 'react-jhipster'; // eslint-disable-line

import MenuItem from 'app/shared/layout/menus/menu-item'; // eslint-disable-line

const EntitiesMenu = () => {
  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/organisateur">
        <Translate contentKey="global.menu.entities.organisateur" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/sondage">
        <Translate contentKey="global.menu.entities.sondage" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/option">
        <Translate contentKey="global.menu.entities.option" />
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
