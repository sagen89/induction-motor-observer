package org.observer.repositories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.observer.model.ScopeEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Function;

@Repository
public class ScopeDAO extends AbstractHibernateDao {

    private final Logger logger = LogManager.getLogger(ScopeDAO.class);

    public ScopeDAO() {
        super();
        settClass(ScopeEntity.class);
    }

    public ScopeEntity save(ScopeEntity entity) {
        Function<Session, ScopeEntity> save = session ->
                (ScopeEntity) findOneById(session, (int) session.save(entity));

        try {
            return (ScopeEntity) fromSessionWithTransaction(save);
        } catch (RuntimeException e) {
            logger.error("When saving entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public ScopeEntity update(ScopeEntity entity) {

        Function<Session, ScopeEntity> update = session ->
                session.merge(entity);
        try {
            return (ScopeEntity) fromSessionWithTransaction(update);
        } catch (RuntimeException e) {
            logger.error("When updating entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public void remove(ScopeEntity entity) {
        try {
            inSessionWithTransaction(delete(entity.getId()));
        } catch (RuntimeException e) {
            logger.error("When deleting entity {}" +
                    " errors occurred: {}", entity, e);
        }
    }

    public List<ScopeEntity> getScopeEntities(Session session) {
        return  getEntities(session);
    }
    
}
