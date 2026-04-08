import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './sondage.reducer';

export const SondageDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const sondageEntity = useAppSelector(state => state.sondage.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="sondageDetailsHeading">
          <Translate contentKey="sondageApp.sondage.detail.title">Sondage</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{sondageEntity.id}</dd>
          <dt>
            <span id="nom">
              <Translate contentKey="sondageApp.sondage.nom">Nom</Translate>
            </span>
          </dt>
          <dd>{sondageEntity.nom}</dd>
          <dt>
            <span id="description">
              <Translate contentKey="sondageApp.sondage.description">Description</Translate>
            </span>
          </dt>
          <dd>{sondageEntity.description}</dd>
          <dt>
            <span id="dateCreation">
              <Translate contentKey="sondageApp.sondage.dateCreation">Date Creation</Translate>
            </span>
          </dt>
          <dd>
            {sondageEntity.dateCreation ? <TextFormat value={sondageEntity.dateCreation} type="date" format={APP_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <Translate contentKey="sondageApp.sondage.organisateur">Organisateur</Translate>
          </dt>
          <dd>{sondageEntity.organisateur ? sondageEntity.organisateur.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/sondage" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/sondage/${sondageEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default SondageDetail;
