package org.observer.repositories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.observer.model.RecordEntity;
import org.observer.model.SensorEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Function;

@Repository
public class RecordDAO extends AbstractHibernateDao {

    private final Logger logger = LogManager.getLogger(RecordDAO.class);

    public RecordDAO() {
        super();
        settClass(RecordEntity.class);
    }

    public RecordEntity save(RecordEntity entity) {
        Function<Session, RecordEntity> save = session ->
                (RecordEntity) findOneById(session, (int) session.save(entity));

        try {
            return (RecordEntity) fromSessionWithTransaction(save);
        } catch (RuntimeException e) {
            logger.error("When saving entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public RecordEntity update(RecordEntity entity) {

        Function<Session, RecordEntity> update = session ->
                session.merge(entity);
        try {
            return (RecordEntity) fromSessionWithTransaction(update);
        } catch (RuntimeException e) {
            logger.error("When updating entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public void remove(RecordEntity entity) {
        try {
            inSessionWithTransaction(delete(entity.getId()));
        } catch (RuntimeException e) {
            logger.error("When deleting entity {}" +
                    " errors occurred: {}", entity, e);
        }
    }

    public List<RecordEntity> getRecordEntities(Session session) {
        return  getEntities(session);
    }

}
