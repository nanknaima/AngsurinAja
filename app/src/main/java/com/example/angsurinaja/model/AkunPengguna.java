package com.example.angsurinaja.model;

public class AkunPengguna {
    private final String username;
    private final String password;
    private final Peran peran;
    private final int idTerkait;
    private String namaLengkap;
    private String noHp;
    private String alamat;
    private String email;
    private String bio;
    private String foto;

    public AkunPengguna(String username, String password, Peran peran, int idTerkait) {
        this.username = username;
        this.password = password;
        this.peran = peran;
        this.idTerkait = idTerkait;
        this.namaLengkap = "";
        this.noHp = "";
        this.alamat = "";
        this.email = "";
        this.bio = "";
    }

    public boolean cocok(String usernameMasuk, String passwordMasuk) {
        return usernameMasuk != null && passwordMasuk != null
                && username.equalsIgnoreCase(usernameMasuk.trim())
                && password.equals(passwordMasuk);
    }

    public String getUsername() { return username; }
    public Peran getPeran() { return peran; }
    public int getIdTerkait() { return idTerkait; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
}
