import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Organisateur from './organisateur';
import OrganisateurDeleteDialog from './organisateur-delete-dialog';
import OrganisateurDetail from './organisateur-detail';
import OrganisateurUpdate from './organisateur-update';

const OrganisateurRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Organisateur />} />
    <Route path="new" element={<OrganisateurUpdate />} />
    <Route path=":id">
      <Route index element={<OrganisateurDetail />} />
      <Route path="edit" element={<OrganisateurUpdate />} />
      <Route path="delete" element={<OrganisateurDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default OrganisateurRoutes;
