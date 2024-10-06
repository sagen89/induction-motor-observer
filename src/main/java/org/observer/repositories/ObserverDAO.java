package org.observer.repositories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.observer.model.ObserverEntity;
import org.observer.model.SensorEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Function;

@Repository
public class ObserverDAO extends AbstractHibernateDao {

    private final Logger logger = LogManager.getLogger(ObserverDAO.class);

    public ObserverDAO() {
        super();
        settClass(ObserverEntity.class);
    }

    public ObserverEntity save(ObserverEntity entity) {
        Function<Session, ObserverEntity> save = session ->
                session.get(ObserverEntity.class, session.save(entity));

        try {
            return (ObserverEntity) fromSessionWithTransaction(save);
        } catch (RuntimeException e) {
            logger.error("When saving entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }


    public List<ObserverEntity> findObserversBySensorEntity(Session session, SensorEntity sensorEntity) {
        return findByParameter(session, "number.sensorEntity", sensorEntity, Integer.MAX_VALUE);
    }

    public void remove(ObserverEntity entity) {
        try {
            inSessionWithTransaction(delete(entity.getId()));
        } catch (RuntimeException e) {
            logger.error("When deleting entity {}" +
                    " errors occurred: {}", entity, e);
        }
    }

    public List<ObserverEntity> getObserverEntities(Session session) {
        return  getEntities(session);
    }
    
}
