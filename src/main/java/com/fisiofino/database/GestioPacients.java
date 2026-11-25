package com.fisiofino.database;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class GestioPacients {

//Apartat 1: Insercions a partir del XML
    public int CreatePatient(Pacient p) throws SQLException {

        int idPacient = 0;
        /**************** HAS DE COMPLETAR EL CODI *******************/

        String sql = """
                INSERT INTO patient (given_name, family_name, nif, birth_date, gender, address,
                                     city, postal_code, country, telephone, email)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id_patient
                """;

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, p.getGivenName());
            statement.setString(2, p.getFamilyName());
            statement.setString(3, p.getDni());
            statement.setObject(4, p.getBirthDate(), java.sql.Types.DATE);
            statement.setString(5, p.getGender());
            statement.setString(6, p.getAddress());
            statement.setString(7, p.getCity());
            statement.setString(8, p.getPostalCode());
            statement.setString(9, p.getCountry());
            statement.setString(10, p.getTelephone());
            statement.setString(11, p.getEmail());

            try (var result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("No s'ha obtingut l'identificador del pacient inserit");
                }
                idPacient = result.getInt("id_patient");
            }
        }

        return idPacient;
    }

    public boolean CreateMalaltia(MalaltiaPacient mp) throws SQLException {

        boolean malaltiaCreada = false;

        /**************** HAS DE COMPLETAR EL CODI *******************/
        
        return malaltiaCreada;
    }    

    public boolean CreateMalaltiaPacient(MalaltiaPacient mp) throws SQLException {

        boolean malaltiaPacientCreada = false;

        /**************** HAS DE COMPLETAR EL CODI *******************/
        
        return malaltiaPacientCreada;
    }    

//Apartat 2: Cerca de pacient per DNI
    public Pacient findBydniNie(String dni_nie) throws SQLException {
            
        Pacient p = null;
        /**************** HAS DE COMPLETAR EL CODI *******************/

        String sql = """
                SELECT id_patient, given_name, family_name, nif, birth_date, gender, address,
                       city, postal_code, country, telephone, email
                FROM patient
                WHERE nif = ?
                ORDER BY id_patient
                LIMIT 1
                """;

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, dni_nie);

            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    p = new Pacient();
                    p.setIdPatient(result.getInt("id_patient"));
                    p.setGivenName(result.getString("given_name"));
                    p.setFamilyName(result.getString("family_name"));
                    p.setDni(result.getString("nif"));
                    p.setBirthDate(result.getObject("birth_date", java.time.LocalDate.class));
                    p.setGender(result.getString("gender"));
                    p.setAddress(result.getString("address"));
                    p.setCity(result.getString("city"));
                    p.setPostalCode(result.getString("postal_code"));
                    p.setCountry(result.getString("country"));
                    p.setTelephone(result.getString("telephone"));
                    p.setEmail(result.getString("email"));
                }
            }
        }

        return  p;
    }

//Apartat 3: Malalties del pacient
    public List<MalaltiaPacient> findDiseaseBydniNie(String dni_nie) throws SQLException {
        List<MalaltiaPacient> malaltiespacient = new ArrayList<MalaltiaPacient>();

        /**************** HAS DE COMPLETAR EL CODI *******************/    

        return malaltiespacient;
    }

//Apartat 4: Llistar tots els pacients
    public List<Pacient> findAllPacients () throws SQLException {
        List<Pacient> pacients = new ArrayList<>();

        /**************** HAS DE COMPLETAR EL CODI *******************/
        
        return pacients;
    }

//Apartat 5: Modificar l'estat d'una malaltia d'un pacient
    public boolean updateStatus (int idPacient, String snomedCode, String status) throws SQLException {
        boolean modificat = false;

        /**************** HAS DE COMPLETAR EL CODI *******************/

        return  modificat;
    }

// funcions i mètodes accesoris i necessaris per saber si s'ha d'insertar o modificar    
    public boolean findMalaltia (String SnomedCode) throws SQLException {
        boolean esMalaltia = false;
        
        /**************** HAS DE COMPLETAR EL CODI *******************/
        
        return esMalaltia;
    }

    public boolean findMalaltiaPacient (String dniPacient, String SnomedCode, String status) throws SQLException {
        boolean esMalaltiaPacient = false;

        /**************** HAS DE COMPLETAR EL CODI *******************/
        
        return esMalaltiaPacient;
    }


}
