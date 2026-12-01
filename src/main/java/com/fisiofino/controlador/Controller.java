package com.fisiofino.controlador;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import com.fisiofino.LectorXML;
import com.fisiofino.database.GestioPacients;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;
import com.fisiofino.vista.MenuView;

public class Controller {

    private final MenuView vista;
    private final GestioPacients gestiopacients;

    public Controller(MenuView vista, GestioPacients gestiopacients) {
        this.vista = vista;
        this.gestiopacients = gestiopacients;
    }

    public void inicia() {
        vista.mostraBenvinguda();
        boolean sortir = false;

        while (!sortir) {
            vista.MenuOpcions();
            try {
                String opcio = vista.demanaOpcio();
                if (opcio == null) break;

                switch (opcio.toUpperCase()) {
                    case "1": /************** Crida als mètodes que fan la carregarXml(); ************/
                    /*************** HAS DE COMPLETAR EL CODI ******************/
                    carregarXml();
                        break;
                    case "2": /************** consultarInfoPersonal(); *******************************/ 
                    /*************** HAS DE COMPLETAR EL CODI ******************/
                    consultarInfoPersonal();
                        break;
                    case "3": /************** consultarInfoMedica(); *********************************/   
                    /*************** HAS DE COMPLETAR EL CODI ******************/
                    consultarInfoMedica();
                        break;
                    case "4": /************** consultarTots(); ***************************************/         
                    /*************** HAS DE COMPLETAR EL CODI ******************/
                    consultarTots(); 
                        break;
                    case "5": /************** modificarEstat(); **************************************/        
                    /*************** HAS DE COMPLETAR EL CODI ******************/
                    modificarEstat();
                        break;
                    case "X": sortir = true;                break;
                    default:  vista.mostraError("Opció no vàlida");
                }
            } catch (IOException e) {
                vista.mostraError("Error de lectura: " + e.getMessage());
                sortir = true;
            } catch (Exception e) {
                vista.mostraError(e.toString());
            }
        }
        
        vista.mostraMissatge("Fins aviat!");
    }

    private void carregarXml() throws Exception {
        Path xml = Path.of("pacientes_bluebutton.xml");
        List<Pacient> pacients = LectorXML.llegirPacients(xml);
        List<MalaltiaPacient> malalties = LectorXML.llegirMalalties(xml);

        for (Pacient pacient : pacients) {
            gestiopacients.CreatePatient(pacient);
        }

        for (MalaltiaPacient malatia : malalties) {
            if (!gestiopacients.findMalaltia(malatia.getCode())) {
                gestiopacients.CreateMalaltia(malatia);
            }
            gestiopacients.CreateMalaltiaPacient(malatia);
        }
        vista.mostraMissatge("Informació carregada correctament");
    }

    private void consultarInfoPersonal() throws Exception {
        String nif = vista.demana( "Nif: ");
        Pacient p = gestiopacients.findBydniNie(nif);
        if (p == null) {
            vista.mostraMissatge("Pacient no existeix");
        } else {
            vista.mostraPacient(p);
        }
    }

    private void consultarInfoMedica() throws Exception {
        String nif = vista.demana( "Nif: ");
        Pacient p = gestiopacients.findBydniNie(nif);
        if (p == null) {
            vista.mostraMissatge("Pacient no existeix");
        } else {
            List<MalaltiaPacient> list = gestiopacients.findDiseaseBydniNie(nif);
            if (list.isEmpty()) {
                vista.mostraMissatge("Pacient sense malalties registrats");
            } else {
                vista.mostraMalaltiesPacient(list);
            }
        }
    }

    private void consultarTots() throws Exception {
        List<Pacient> pacients = gestiopacients.findAllPacients();
        if (pacients.isEmpty()) {
            vista.mostraMissatge("No hi ha pacients registrats");
        } else {
            vista.mostraPacients(pacients);
        }
    }

    private void modificarEstat() throws Exception {
        String nif = vista.demana( "Nif: ");
        Pacient p = gestiopacients.findBydniNie(nif);
        if (p == null) {
            vista.mostraMissatge("Pacient no existeix");
        } else {
            String code = vista.demana("Codi: ");
            String status = vista.demana("Nou estat: ");
            if (gestiopacients.updateStatus(p.getIdPatient(), code, status)) {
                vista.mostraMissatge("Estat modificat");
            } else {
                vista.mostraMissatge("No hi ha diagnosis amb el codi");
            }
        }
    }


}
