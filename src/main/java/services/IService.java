package services;

import java.util.List;

public interface IService<T> {
    void create(T t);
    void delete(T t);
    void update(T t);

    List<T> readAll();
    T readById(int id);
    
    // Enhanced methods that provide operation status
    default boolean createWithStatus(T t) {
        create(t);
        return true;
    }
    
    default boolean updateWithStatus(T t) {
        update(t);
        return true;
    }
    
    default boolean deleteWithStatus(T t) {
        delete(t);
        return true;
    }
}
