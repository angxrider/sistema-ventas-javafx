// Hernandez Virgen Angel Lionel
module com.mycompany.sistemaventas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.base;

    opens com.mycompany.sistemaventas.controladores to javafx.fxml;
    opens edu.utj.dsm.poo.sistema.ventas.modelos to javafx.base;

    exports com.mycompany.sistemaventas.controladores;
    exports com.mycompany.sistemaventas.bd;
    exports com.mycompany.sistemaventas.dao;
    exports edu.utj.dsm.poo.sistema.ventas.modelos;
}
