package org.observer.repositories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.observer.model.ChartEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Function;

@Repository
public class ChartDAO extends AbstractHibernateDao {

    private final Logger logger = LogManager.getLogger(ChartDAO.class);

    public ChartDAO() {
        super();
        settClass(ChartEntity.class);
    }

    public ChartEntity save(ChartEntity entity) {
        Function<Session, ChartEntity> save = session ->
                (ChartEntity) findOneById(session, (int) session.save(entity));

        try {
            return (ChartEntity) fromSessionWithTransaction(save);
        } catch (RuntimeException e) {
            logger.error("When saving entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public ChartEntity update(ChartEntity entity) {

        Function<Session, ChartEntity> update = session ->
                session.merge(entity);
        try {
            return (ChartEntity) fromSessionWithTransaction(update);
        } catch (RuntimeException e) {
            logger.error("When updating entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public void remove(ChartEntity entity) {
        try {
            inSessionWithTransaction(delete(entity.getId()));
        } catch (RuntimeException e) {
            logger.error("When deleting entity {}" +
                    " errors occurred: {}", entity, e);
        }
    }

    public List<ChartEntity> getChartEntities(Session session) {
        return  getEntities(session);
    }
    
}
