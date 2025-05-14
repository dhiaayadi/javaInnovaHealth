package service;


import java.util.List;

public interface IService<T> {
    boolean create(T t);
    boolean delete(T t);
    boolean update(T t);

    List<T> readAll();
    T readById(int id);
}
