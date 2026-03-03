package codefive.pdf.dto;

import java.util.List;

public class LetterRequest {
    private String facultad;
    private String nombreanio;
    private String fecha;
    private String numeroCarta;

    private String destinatarioNombre;
    private String destinatarioCargo;
    private String destinatarioEmpresa;
    private String destinatarioCiudad;

    private String saludo;
    private String cuerpo1;
    private String cuerpo2;
    private String cuerpo3;
    private String despedida;

    private String firmaNombre;
    private String firmaCargo;

    private List<Estudiante> estudiantes;

    // ==== Getters y Setters ====
    public String getFacultad() {
        return facultad;
    }
    public void setFacultad(String facultad) {
        this.facultad = facultad;
    }

    public String getNombreanio() {
        return nombreanio;
    }
    public void setNombreanio(String nombreanio) {
        this.nombreanio = nombreanio;
    }

    public String getFecha() {
        return fecha;
    }
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getNumeroCarta() {
        return numeroCarta;
    }
    public void setNumeroCarta(String numeroCarta) {
        this.numeroCarta = numeroCarta;
    }

    public String getDestinatarioNombre() {
        return destinatarioNombre;
    }
    public void setDestinatarioNombre(String destinatarioNombre) {
        this.destinatarioNombre = destinatarioNombre;
    }

    public String getDestinatarioCargo() {
        return destinatarioCargo;
    }
    public void setDestinatarioCargo(String destinatarioCargo) {
        this.destinatarioCargo = destinatarioCargo;
    }

    public String getDestinatarioEmpresa() {
        return destinatarioEmpresa;
    }
    public void setDestinatarioEmpresa(String destinatarioEmpresa) {
        this.destinatarioEmpresa = destinatarioEmpresa;
    }

    public String getDestinatarioCiudad() {
        return destinatarioCiudad;
    }
    public void setDestinatarioCiudad(String destinatarioCiudad) {
        this.destinatarioCiudad = destinatarioCiudad;
    }

    public String getSaludo() {
        return saludo;
    }
    public void setSaludo(String saludo) {
        this.saludo = saludo;
    }

    public String getCuerpo1() {
        return cuerpo1;
    }
    public void setCuerpo1(String cuerpo1) {
        this.cuerpo1 = cuerpo1;
    }

    public String getCuerpo2() {
        return cuerpo2;
    }
    public void setCuerpo2(String cuerpo2) {
        this.cuerpo2 = cuerpo2;
    }

    public String getCuerpo3() {
        return cuerpo3;
    }
    public void setCuerpo3(String cuerpo3) {
        this.cuerpo3 = cuerpo3;
    }

    public String getDespedida() {
        return despedida;
    }
    public void setDespedida(String despedida) {
        this.despedida = despedida;
    }

    public String getFirmaNombre() {
        return firmaNombre;
    }
    public void setFirmaNombre(String firmaNombre) {
        this.firmaNombre = firmaNombre;
    }

    public String getFirmaCargo() {
        return firmaCargo;
    }
    public void setFirmaCargo(String firmaCargo) {
        this.firmaCargo = firmaCargo;
    }

    public List<Estudiante> getEstudiantes() {
        return estudiantes;
    }
    public void setEstudiantes(List<Estudiante> estudiantes) {
        this.estudiantes = estudiantes;
    }
}
