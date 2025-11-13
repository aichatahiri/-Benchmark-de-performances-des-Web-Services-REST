package com.example;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.grizzly.http.server.NetworkListener;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.jackson.JacksonFeature;

import java.io.IOException;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;

public class Main {

    private static int PORT = 8080; // port par défaut
    public static String BASE_URI;

    // Cherche automatiquement un port libre si celui par défaut est occupé
    private static int findFreePort(int defaultPort) {
        int port = defaultPort;
        while (true) {
            try (ServerSocket socket = new ServerSocket()) {
                socket.bind(new InetSocketAddress(port));
                return port; // port libre trouvé
            } catch (IOException e) {
                port++; // essaie le port suivant
            }
        }
    }

    public static HttpServer startServer() {
        PORT = findFreePort(PORT);
        BASE_URI = "http://0.0.0.0:" + PORT + "/api/";

        final ResourceConfig rc = new ResourceConfig()
                .packages("com.example.resources") // package où se trouvent vos endpoints REST
                .register(JacksonFeature.class);   // JSON via Jackson

        try {
            HttpServer server = GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
            // Affiche le port choisi
            System.out.println("Server démarré sur le port : " + PORT);
            return server;
        } catch (RuntimeException e) {
            if (e.getCause() instanceof BindException) {
                System.err.println("Port " + PORT + " déjà utilisé. Impossible de démarrer le serveur.");
            }
            throw e;
        }
    }

    public static void main(String[] args) throws IOException {
        // Si un port est passé en argument, on l'utilise comme point de départ
        if (args.length > 0) {
            try {
                PORT = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Argument de port invalide. Utilisation du port par défaut 8080.");
            }
        }

        final HttpServer server = startServer();

        System.out.println("Appuyez sur Entrée pour arrêter le serveur...");
        System.in.read();
        server.shutdownNow();
    }
}


