package entite;

import Controllers.SignupController;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class OAuthCallbackServlet extends HttpServlet {
    private OAuthService oAuthService;

    @Override
    public void init() throws ServletException {
        oAuthService = new OAuthService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        String requestUri = request.getRequestURI();
        String code = request.getParameter("code");

        if (code == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing authorization code");
            return;
        }

        try {
            SignupController signupController = (SignupController) request.getServletContext().getAttribute("signupController");
            System.out.println("SignupController retrieved in OAuthCallbackServlet: " + signupController);
            if (signupController == null) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "SignupController non initialisé");
                return;
            }

            // Determine the provider based on the URI
            String provider = null;
            if (pathInfo != null) {
                if (pathInfo.equals("/google")) {
                    provider = "google";
                } else if (pathInfo.equals("/facebook")) {
                    provider = "facebook";
                }
            } else if (requestUri.endsWith("/connect/facebook/check")) {
                provider = "facebook";
            }

            if (provider != null) {
                signupController.handleOAuthCallback(provider, code);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown OAuth provider");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error processing OAuth callback: " + e.getMessage());
        }
    }

    }