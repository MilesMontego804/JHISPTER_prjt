import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getOrganisateurs } from 'app/entities/organisateur/organisateur.reducer';
import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';

import { createEntity, getEntity, reset, updateEntity } from './sondage.reducer';

export const SondageUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const organisateurs = useAppSelector(state => state.organisateur.entities);
  const sondageEntity = useAppSelector(state => state.sondage.entity);
  const loading = useAppSelector(state => state.sondage.loading);
  const updating = useAppSelector(state => state.sondage.updating);
  const updateSuccess = useAppSelector(state => state.sondage.updateSuccess);

  const handleClose = () => {
    navigate('/sondage');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getOrganisateurs({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }
    values.dateCreation = convertDateTimeToServer(values.dateCreation);

    const entity = {
      ...sondageEntity,
      ...values,
      organisateur: organisateurs.find(it => it.id.toString() === values.organisateur?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {
          dateCreation: displayDefaultDateTime(),
        }
      : {
          ...sondageEntity,
          dateCreation: convertDateTimeFromServer(sondageEntity.dateCreation),
          organisateur: sondageEntity?.organisateur?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="sondageApp.sondage.home.createOrEditLabel" data-cy="SondageCreateUpdateHeading">
            <Translate contentKey="sondageApp.sondage.home.createOrEditLabel">Create or edit a Sondage</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="sondage-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('sondageApp.sondage.nom')}
                id="sondage-nom"
                name="nom"
                data-cy="nom"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('sondageApp.sondage.description')}
                id="sondage-description"
                name="description"
                data-cy="description"
                type="text"
              />
              <ValidatedField
                label={translate('sondageApp.sondage.dateCreation')}
                id="sondage-dateCreation"
                name="dateCreation"
                data-cy="dateCreation"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <ValidatedField
                id="sondage-organisateur"
                name="organisateur"
                data-cy="organisateur"
                label={translate('sondageApp.sondage.organisateur')}
                type="select"
              >
                <option value="" key="0" />
                {organisateurs
                  ? organisateurs.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/sondage" replace variant="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button variant="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default SondageUpdate;
