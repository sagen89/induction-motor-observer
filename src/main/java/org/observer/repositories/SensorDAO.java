package org.observer.repositories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.observer.model.DiagnosableElectricalMachineEntity;
import org.observer.model.SensorEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Function;

@Repository
public class SensorDAO extends AbstractHibernateDao {

    private final Logger logger = LogManager.getLogger(SensorDAO.class);

    public SensorDAO() {
        super();
        settClass(SensorEntity.class);
    }

    public SensorEntity save(SensorEntity entity) {
        Function<Session, SensorEntity> save = session ->
                (SensorEntity) findOneById(session, (int) session.save(entity));

        try {
            return (SensorEntity) fromSessionWithTransaction(save);
        } catch (RuntimeException e) {
            logger.error("When saving entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public SensorEntity update(SensorEntity entity) {

        Function<Session, SensorEntity> update = session ->
                session.merge(entity);
        try {
            return (SensorEntity) fromSessionWithTransaction(update);
        } catch (RuntimeException e) {
            logger.error("When updating entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public void remove(SensorEntity entity) {
        try {
            inSessionWithTransaction(delete(entity.getId()));
        } catch (RuntimeException e) {
            logger.error("When deleting entity {}" +
                    " errors occurred: {}", entity, e);
        }
    }

    public List<SensorEntity> getSensorEntities(Session session) {
        return  getEntities(session);
    }

}
