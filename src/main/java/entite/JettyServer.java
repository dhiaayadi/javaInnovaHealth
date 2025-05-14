package entite;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHandler;
import Controllers.SignupController;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.util.ssl.SslContextFactory;
public class JettyServer {
    private static Server server;

    public static void startServer(SignupController signupController) throws Exception {
        if (signupController == null) {
            System.out.println("SignupController is null when starting JettyServer");
            throw new IllegalArgumentException("SignupController cannot be null");
        }

        server = new Server();
        ServerConnector sslConnector = new ServerConnector(server, getSslContextFactory());
        sslConnector.setPort(8000);
        server.addConnector(sslConnector);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        server.setHandler(context);

        context.setAttribute("signupController", signupController);
        System.out.println("SignupController set in ServletContext: " + signupController);

        context.addServlet(OAuthCallbackServlet.class, "/oauth2callback/*");
        context.addServlet(OAuthCallbackServlet.class, "/connect/facebook/check");

        server.start();
        System.out.println("Serveur Jetty démarré sur le port 8000 avec HTTPS...");
    }

    public static void stopServer() throws Exception {
        if (server != null && server.isRunning()) {
            server.stop();
            server = null;
            System.out.println("Serveur Jetty arrêté.");
        }
    }

    private static SslContextFactory.Server getSslContextFactory() {
        SslContextFactory.Server sslContextFactory = new SslContextFactory.Server();
        sslContextFactory.setKeyStorePath("keystore.p12");
        sslContextFactory.setKeyStoreType("PKCS12");
        sslContextFactory.setKeyStorePassword("password");
        sslContextFactory.setKeyManagerPassword("password");
        return sslContextFactory;
    }
}

