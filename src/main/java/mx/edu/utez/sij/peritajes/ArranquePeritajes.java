package mx.edu.utez.sij.peritajes;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import mx.edu.utez.sij.nucleo.contratos.Contratos;
import mx.edu.utez.sij.peritajes.model.dao.DictamenConsultaDao;

// Se ejecuta una vez al iniciar la aplicación: registra los contratos que Peritajes OFRECE a otros módulos.
// - DictamenConsultaApi: Audiencias y Segunda Instancia leen los dictámenes entregados (docs/CONTRATOS.md 5.2).
@WebListener
public class ArranquePeritajes implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        Contratos.registrar(new DictamenConsultaDao());
    }
}
