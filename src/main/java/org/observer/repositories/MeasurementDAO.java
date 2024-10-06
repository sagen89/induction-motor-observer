package org.observer.repositories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.observer.model.MeasurementEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Function;

@Repository
public class MeasurementDAO extends AbstractHibernateDao {

    private final Logger logger = LogManager.getLogger(MeasurementDAO.class);

    public MeasurementDAO() {
        super();
        settClass(MeasurementEntity.class);
    }

    public MeasurementEntity save(MeasurementEntity entity) {
        Function<Session, MeasurementEntity> save = session ->
                (MeasurementEntity) findOneById(session, (int) session.save(entity));

        try {
            return (MeasurementEntity) fromSessionWithTransaction(save);
        } catch (RuntimeException e) {
            logger.error("When saving entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public MeasurementEntity update(MeasurementEntity entity) {

        Function<Session, MeasurementEntity> update = session ->
                session.merge(entity);
        try {
            return (MeasurementEntity) fromSessionWithTransaction(update);
        } catch (RuntimeException e) {
            logger.error("When updating entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public void remove(MeasurementEntity entity) {
        try {
            inSessionWithTransaction(delete(entity.getId()));
        } catch (RuntimeException e) {
            logger.error("When deleting entity {}" +
                    " errors occurred: {}", entity, e);
        }
    }

    public List<MeasurementEntity> getMeasurementEntities(Session session) {
        return  getEntities(session);
    }
    
}
