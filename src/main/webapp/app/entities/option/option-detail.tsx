import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './option.reducer';

export const OptionDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const optionEntity = useAppSelector(state => state.option.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="optionDetailsHeading">
          <Translate contentKey="sondageApp.option.detail.title">Option</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{optionEntity.id}</dd>
          <dt>
            <span id="libelle">
              <Translate contentKey="sondageApp.option.libelle">Libelle</Translate>
            </span>
          </dt>
          <dd>{optionEntity.libelle}</dd>
          <dt>
            <span id="compteur">
              <Translate contentKey="sondageApp.option.compteur">Compteur</Translate>
            </span>
          </dt>
          <dd>{optionEntity.compteur}</dd>
          <dt>
            <Translate contentKey="sondageApp.option.sondage">Sondage</Translate>
          </dt>
          <dd>{optionEntity.sondage ? optionEntity.sondage.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/option" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/option/${optionEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default OptionDetail;
