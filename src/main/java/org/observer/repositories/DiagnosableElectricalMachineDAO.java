package org.observer.repositories;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.observer.model.DiagnosableElectricalMachineEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Function;

@Repository
public class DiagnosableElectricalMachineDAO extends AbstractHibernateDao {

    private final Logger logger = LogManager.getLogger(DiagnosableElectricalMachineDAO.class);

    public DiagnosableElectricalMachineDAO() {
        super();
        settClass(DiagnosableElectricalMachineEntity.class);
    }

    public DiagnosableElectricalMachineEntity save(DiagnosableElectricalMachineEntity entity) {
        Function<Session, DiagnosableElectricalMachineEntity> save = session ->
                (DiagnosableElectricalMachineEntity) findOneById(session, (int) session.save(entity));

        try {
            return (DiagnosableElectricalMachineEntity) fromSessionWithTransaction(save);
        } catch (RuntimeException e) {
            logger.error("When saving entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public DiagnosableElectricalMachineEntity update(DiagnosableElectricalMachineEntity entity) {

        Function<Session, DiagnosableElectricalMachineEntity> update = session ->
                session.merge(entity);
        try {
            return (DiagnosableElectricalMachineEntity) fromSessionWithTransaction(update);
        } catch (RuntimeException e) {
            logger.error("When updating entity {}" +
                    " errors occurred: {}", entity, e);
            return null;
        }
    }

    public void remove(DiagnosableElectricalMachineEntity entity) {
        try {
            inSessionWithTransaction(delete(entity.getId()));
        } catch (RuntimeException e) {
            logger.error("When deleting entity {}" +
                    " errors occurred: {}", entity, e);
        }
    }

    public List<DiagnosableElectricalMachineEntity> getDiagnosableElectricalMachineEntities(Session session) {
        return  getEntities(session);
    }

}
