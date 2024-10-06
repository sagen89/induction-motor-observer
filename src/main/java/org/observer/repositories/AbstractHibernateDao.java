package org.observer.repositories;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.FlushModeType;
import lombok.Setter;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

@Repository
public class AbstractHibernateDao<T> {

    private Class<T> tClass;
    @Autowired
    @Setter
    private EntityManagerFactory entityManagerFactory;


    public void settClass(Class<T> tClass) {
        this.tClass = tClass;
    }

    public Session getSession() {
        return entityManagerFactory.createEntityManager()
                .unwrap(Session.class);
    }

    public void inSession(Consumer<Session> action) {
        try (Session session = getSession()) {
            session.setFlushMode(FlushModeType.COMMIT);
            action.accept(session);
        }
    }

    public void inSessionWithTransaction(Consumer<Session> action) {
        inSession(
                session -> {
                    Transaction tx = session.getTransaction();
                    try {
                        tx.begin();
                        action.accept(session);
                        tx.commit();
                    } catch (HibernateException hex) {
                        if (tx != null) {
                            tx.rollback();
                        } else {
                            throw new RuntimeException(hex);
                        }
                    } finally {
                        session.close();
                    }
                }
        );
    }

    public <T> T fromSession(Function<Session, T> action) {
        try (Session session = getSession()) {
            session.setFlushMode(FlushModeType.COMMIT);
            return action.apply(session);
        }
    }

    public <T> T fromSessionWithTransaction(Function<Session, T> action) {
        return fromSession(
                session -> {
                    T result = null;
                    Transaction tx = session.getTransaction();
                    try {
                        tx.begin();
                        result = action.apply(session);
                        tx.commit();
                    } catch (HibernateException hex) {
                        if (tx != null) {
                            tx.rollback();
                        } else {
                            throw new RuntimeException(hex);
                        }
                    } finally {
                        session.close();
                    }
                    return result;
                }
        );
    }

    public T findOneById(Session session, int id) {
        return session.get(tClass, id);
    }

    public T findOneById(int id) {
        return fromSession(session -> session.get(tClass, id));
    }

    public List<T> getEntities(Session session) {
        return session
                .createSelectionQuery("from " + tClass.getSimpleName(),
                        tClass).getResultList();
    }

    public List<T> getEntities() {
        return fromSession(session -> session.createSelectionQuery("from " + tClass.getSimpleName(),
                tClass).getResultList());
    }

    public void delete(Session session, T entity) {
        session.remove(session.merge(entity));
    }

    public Consumer<Session> delete(int id) {
        Consumer<Session> delete = session -> {
            T findEntity = findOneById(session, id);
            session.remove(session.merge(findEntity));
        };
        return delete;
    }

    public Consumer<Session> delete(T entity) {
        Consumer<Session> delete = session -> {
            T findEntity = session.get(tClass, entity);
            session.remove(session.merge(findEntity));
        };
        return delete;
    }

    protected List<T> findByParameter(Session session, String field,
                                      T parameter, int limit) {

        List<T> result = session
                .createSelectionQuery("from " + tClass.getSimpleName() +
                        " where " + field + " = :parameter", tClass)
                .setParameter("parameter", parameter)
                .setMaxResults(limit)
                .list();
        if (result.size() == 0) {
            return List.of();
        }
        return result;
    }

    protected List<T> findByParameter(String field,
                                      T parameter, int limit) {
        List<T> result = fromSession(session -> session
                .createSelectionQuery("from " + tClass.getSimpleName() +
                        " where " + field + " = :parameter", tClass)
                .setParameter("parameter", parameter)
                .setMaxResults(limit)
                .list());

        if (result.size() == 0) {
            return List.of();
        }

        return result;
    }

    public T findMax(String field) {
        return fromSession(session -> session
                .createSelectionQuery("from " + tClass.getSimpleName() + " order by " + field + " desc",
                        tClass).setMaxResults(1).getSingleResult());
    }

}
