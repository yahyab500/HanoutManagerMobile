package entity;

import java.sql.Date;

public class User {
    private int user_id;
    private String role;
    private String nom;
    private String prenom;
    private String raisonSociale;
    private String telephone;
    private String agentContact;
    private Date dateCreation;
    private String login;
    private String mdp;

    public User(int user_id, String role, String nom, String prenom, String raisonSociale, String telephone, String agentContact, Date dateCreation, String login, String mdp) {
        this.user_id = user_id;
        this.role = role;
        this.nom = nom;
        this.prenom = prenom;
        this.raisonSociale = raisonSociale;
        this.telephone = telephone;
        this.agentContact = agentContact;
        this.dateCreation = dateCreation;
        this.login = login;
        this.mdp = mdp;
    }

    public User(){};

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public void setRaisonSociale(String raisonSociale) {
        this.raisonSociale = raisonSociale;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAgentContact() {
        return agentContact;
    }

    public void setAgentContact(String agentContact) {
        this.agentContact = agentContact;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Date dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMdp() {
        return mdp;
    }

    public void setMdp(String mdp) {
        this.mdp = mdp;
    }
}
