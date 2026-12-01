package com.fisiofino.database;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class GestioPacients {

//Apartat 1: Insercions a partir del XML
    public int CreatePatient(Pacient p) throws SQLException {

        int idPacient = 0;
        /**************** HAS DE COMPLETAR EL CODI *******************/

        Pacient pacientExistent = findBydniNie(p.getDni());
        if (pacientExistent != null) {
            return pacientExistent.getIdPatient();
        }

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
        if (findMalaltia(mp.getCode())) {
            return false;
        }

        String sql = """
                INSERT INTO disease (snomed_code, name_disease)
                VALUES (?, ?)
                """;

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, Long.parseLong(mp.getCode()));
            statement.setString(2, mp.getName());
            malaltiaCreada = statement.executeUpdate() > 0;
        }

        return malaltiaCreada;
    }    

    public boolean CreateMalaltiaPacient(MalaltiaPacient mp) throws SQLException {

        boolean malaltiaPacientCreada = false;

        /**************** HAS DE COMPLETAR EL CODI *******************/
        String dni = mp.getDniPacient();
        String code = mp.getCode();
        if (findMalaltiaPacient(dni, code, "Activo")) {
            return false;
        }

        boolean mateixDiagnostic = findDiseaseBydniNie(dni).stream()
                .anyMatch(diagnostic -> code.equals(diagnostic.getCode())
                        && Objects.equals(mp.getStatus(), diagnostic.getStatus())
                        && Objects.equals(mp.getTreatment(), diagnostic.getTreatment()));
        if (mateixDiagnostic) {
            return false;
        }

        String sql = """
                INSERT INTO patient_disease (id_patient, snomed_code, status, treatment)
                SELECT id_patient, ?, ?, ?
                FROM patient
                WHERE nif = ?
                """;

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, Long.parseLong(mp.getCode()));
            statement.setString(2, mp.getStatus());
            statement.setString(3, mp.getTreatment());
            statement.setString(4, mp.getDniPacient());
            malaltiaPacientCreada = statement.executeUpdate() > 0;
        }

        return malaltiaPacientCreada;
    }    

//Apartat 2: Cerca de pacient per DNI
    public Pacient findBydniNie(String dni_nie) throws SQLException {
        Pacient p = null;
        /**************** HAS DE COMPLETAR EL CODI *******************/

        String sql = """
                SELECT *
                FROM patient
                WHERE nif = ?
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

        String sql = """
                SELECT *
                FROM patient p
                JOIN patient_disease pd USING (id_patient)
                JOIN disease d USING (snomed_code)
                WHERE p.nif = ?
                """;

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, dni_nie);

            try (var result = statement.executeQuery()) {
                while (result.next()) {
                    MalaltiaPacient mp = new MalaltiaPacient();
                    mp.setDniPacient(result.getString("nif"));
                    mp.setCode(result.getString("snomed_code"));
                    mp.setName(result.getString("name_disease"));
                    mp.setStatus(result.getString("status"));
                    mp.setTreatment(result.getString("treatment"));
                    malaltiespacient.add(mp);
                }
            }
        }
        return malaltiespacient;
    }

//Apartat 4: Llistar tots els pacients
    public List<Pacient> findAllPacients () throws SQLException {
        List<Pacient> pacients = new ArrayList<>();

        /**************** HAS DE COMPLETAR EL CODI *******************/
        String sql = """
                SELECT *
                FROM patient
                ORDER BY id_patient
                """;

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql);
             var result = statement.executeQuery()) {
            while (result.next()) {
                Pacient p = new Pacient();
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
                pacients.add(p);
            }
        }
        return pacients;
    }

//Apartat 5: Modificar l'estat d'una malaltia d'un pacient
    public boolean updateStatus (int idPacient, String snomedCode, String status) throws SQLException {
        boolean modificat = false;

        /**************** HAS DE COMPLETAR EL CODI *******************/
        String sql = """
                UPDATE patient_disease
                SET status = ?
                WHERE id_patient = ? AND snomed_code = ?
                """;

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, idPacient);
            statement.setLong(3, Long.parseLong(snomedCode));
            modificat = statement.executeUpdate() > 0;
        }

        return  modificat;
    }

// funcions i mètodes accesoris i necessaris per saber si s'ha d'insertar o modificar    
    public boolean findMalaltia (String SnomedCode) throws SQLException {
        boolean esMalaltia = false;
        
        /**************** HAS DE COMPLETAR EL CODI *******************/
        String sql = "SELECT * FROM disease WHERE snomed_code = ?";

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, Long.parseLong(SnomedCode));

            try (var result = statement.executeQuery()) {
                esMalaltia = result.next();
            }
        }

        return esMalaltia;
    }

    public boolean findMalaltiaPacient (String dniPacient, String SnomedCode, String status) throws SQLException {
        boolean esMalaltiaPacient = false;

        /**************** HAS DE COMPLETAR EL CODI *******************/
         String sql = """
                SELECT *
                FROM patient_disease pd
                JOIN patient p ON p.id_patient = pd.id_patient
                WHERE p.nif = ? AND pd.snomed_code = ?
                AND pd.status IS NOT DISTINCT FROM ?
                """;

        try (var connection = Connexio.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, dniPacient);
            statement.setLong(2, Long.parseLong(SnomedCode));
            statement.setString(3, status);

            try (var result = statement.executeQuery()) {
                esMalaltiaPacient = result.next();
            }
        }

        return esMalaltiaPacient;
    }


}
