package com.sopanchat.dto;

public class HasilEkstraksiKlinikDTO {
    private String nomorSurat;
    private String diagnosa;
    private String periodeIstirahat;

    public HasilEkstraksiKlinikDTO() {}

    public HasilEkstraksiKlinikDTO(String nomorSurat, String diagnosa, String periodeIstirahat) {
        this.nomorSurat = nomorSurat;
        this.diagnosa = diagnosa;
        this.periodeIstirahat = periodeIstirahat;
    }

    public String getNomorSurat() { return nomorSurat; }
    public void setNomorSurat(String nomorSurat) { this.nomorSurat = nomorSurat; }
    public String getDiagnosa() { return diagnosa; }
    public void setDiagnosa(String diagnosa) { this.diagnosa = diagnosa; }
    public String getPeriodeIstirahat() { return periodeIstirahat; }
    public void setPeriodeIstirahat(String periodeIstirahat) { this.periodeIstirahat = periodeIstirahat; }
}
