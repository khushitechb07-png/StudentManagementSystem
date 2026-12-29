package com.sms.model;

import java.io.Serializable;

/**
 * Abstract base class representing any database entity with a primary key ID.
 *
 * OOP Concepts Demonstrated:
 * - Abstraction: Defines common structure and an abstract method getDisplayLabel().
 * - Encapsulation: Keeps the ID field protected with public getter/setter methods.
 */
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    protected int id;

    public BaseEntity() {
    }

    public BaseEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns a short human-readable label for this entity.
     * Subclasses must override this method (Polymorphism).
     */
    public abstract String getDisplayLabel();
}
