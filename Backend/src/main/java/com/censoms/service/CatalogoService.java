package com.censoms.service;

import com.censoms.exception.DuplicateResourceException;
import com.censoms.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class CatalogoService<T, ID> {
    private final JpaRepository<T, ID> repository;
    private final Function<T, ID> idGetter;
    private final Function<T, String> descripcionGetter;
    private final BiConsumer<T, String> descripcionSetter;
    private final BiConsumer<T, Boolean> estadoSetter;
    private final String nombre;

    public CatalogoService(JpaRepository<T, ID> repository, Function<T, ID> idGetter,
                           Function<T, String> descripcionGetter, BiConsumer<T, String> descripcionSetter,
                           BiConsumer<T, Boolean> estadoSetter, String nombre) {
        this.repository = repository;
        this.idGetter = idGetter;
        this.descripcionGetter = descripcionGetter;
        this.descripcionSetter = descripcionSetter;
        this.estadoSetter = estadoSetter;
        this.nombre = nombre;
    }

    public List<T> listar() { return repository.findAll(); }

    public T buscarPorId(ID id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe " + nombre + " con id " + id));
    }

    public T crear(T entity, String descripcion, boolean estado, Function<String, Boolean> existsByDescripcion) {
        if (existsByDescripcion != null && existsByDescripcion.apply(descripcion)) {
            throw new DuplicateResourceException("Ya existe " + nombre + " con descripción " + descripcion);
        }
        descripcionSetter.accept(entity, descripcion);
        estadoSetter.accept(entity, estado);
        return repository.save(entity);
    }

    public T actualizar(ID id, String descripcion, boolean estado, Function<String, Boolean> existsByDescripcion) {
        T entity = buscarPorId(id);
        String actual = descripcionGetter.apply(entity);
        if (existsByDescripcion != null && descripcion != null && !descripcion.equals(actual) && existsByDescripcion.apply(descripcion)) {
            throw new DuplicateResourceException("Ya existe " + nombre + " con descripción " + descripcion);
        }
        descripcionSetter.accept(entity, descripcion);
        estadoSetter.accept(entity, estado);
        return repository.save(entity);
    }

    public void eliminar(ID id) { repository.delete(buscarPorId(id)); }
}
