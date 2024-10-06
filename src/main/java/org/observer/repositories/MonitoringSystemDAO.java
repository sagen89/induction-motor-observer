package org.observer.repositories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.observer.model.MonitoringSystemEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Function;

@Repository
public class MonitoringSystemDAO extends AbstractHibernateDao {

    private final Logger logger = LogManager.getLogger(MonitoringSystemDAO.class);

    public MonitoringSystemDAO() {
        super();
        settClass(MonitoringSystemEntity.class);
    }

    public MonitoringSystemEntity save(MonitoringSystemEntity entity) {
        Function<Session, MonitoringSystemEntity> save = session ->
                (MonitoringSystemEntity) findOneById(session, (int) session.save(entity));

        try {
            return (MonitoringSystemEntity) fromSessionWithTransaction(save);
        } catch (RuntimeException e) {
            logger.error("When saving entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public MonitoringSystemEntity findById(Session session, int id) {
        return session.find(MonitoringSystemEntity.class, id);
    }

    public MonitoringSystemEntity update(MonitoringSystemEntity entity) {

        Function<Session, MonitoringSystemEntity> update = session ->
                session.merge(entity);
        try {
            return (MonitoringSystemEntity) fromSessionWithTransaction(update);
        } catch (RuntimeException e) {
            logger.error("When updating entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public void remove(MonitoringSystemEntity entity) {
        try {
            inSessionWithTransaction(delete(entity.getId()));
        } catch (RuntimeException e) {
            logger.error("When deleting entity {}" +
                    " errors occurred: {}", entity, e);
        }
    }

    public List<MonitoringSystemEntity> getMonitoringSystemEntities(Session session) {
        return  getEntities(session);
    }
    
}
