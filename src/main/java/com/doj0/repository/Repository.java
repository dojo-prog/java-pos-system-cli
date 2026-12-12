package com.doj0.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface Repository<ID, T> {

    List<T> findAll(); 
    Optional<T> findById(UUID id);
    T save(T instance); 
    void delete(T instance);
}
