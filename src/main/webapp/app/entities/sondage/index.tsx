import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Sondage from './sondage';
import SondageDeleteDialog from './sondage-delete-dialog';
import SondageDetail from './sondage-detail';
import SondageUpdate from './sondage-update';

const SondageRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Sondage />} />
    <Route path="new" element={<SondageUpdate />} />
    <Route path=":id">
      <Route index element={<SondageDetail />} />
      <Route path="edit" element={<SondageUpdate />} />
      <Route path="delete" element={<SondageDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default SondageRoutes;
