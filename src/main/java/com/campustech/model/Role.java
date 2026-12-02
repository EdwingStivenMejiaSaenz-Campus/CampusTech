package com.campustech.model;
public enum Role {
    ADMIN("Administrador"), STUDENT("Estudiante"), TEACHER("Docente"), LAB_MANAGER("Encargado de laboratorio"), COORDINATOR("Coordinador académico");
    private final String label;
    Role(String label) { this.label=label; }
    public String getLabel() { return label; }
}
