package com.sms.dao;

import java.util.List;

/**
 * Generic DAO (Data Access Object) interface defining standard CRUD operations.
 *
 * OOP Concepts Demonstrated:
 * - Interface / Abstraction: Separates "what" operations exist from "how" JDBC executes them.
 * - Polymorphism: StudentDAO and CourseDAO both implement BaseDAO with their own model types.
 * - Generics: Reuses the same contract for different entity types (T).
 */
public interface BaseDAO<T> {

    boolean add(T entity);

    boolean update(T entity);

    boolean delete(int id);

    T getById(int id);

    List<T> getAll();

    int getTotalCount();
}
