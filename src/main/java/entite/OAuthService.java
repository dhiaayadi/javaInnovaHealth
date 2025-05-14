package entite;

import com.github.scribejava.apis.FacebookApi;
import com.github.scribejava.apis.GoogleApi20;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import org.json.JSONObject;

public class OAuthService {
    private static final String GOOGLE_CLIENT_ID = "231442335169-vjaols1ahqov98ajvp8uobidlbq82nqs.apps.googleusercontent.com";
    private static final String GOOGLE_CLIENT_SECRET = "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";
    private static final String GOOGLE_REDIRECT_URI = "https://127.0.0.1:8000/oauth2callback/google";
    private static final String GOOGLE_SCOPE = "email profile";

    private static final String FACEBOOK_CLIENT_ID = "2208009222949195";
    private static final String FACEBOOK_CLIENT_SECRET = "2967b337e51a293cd80b78057fe0c8c2";
    private static final String FACEBOOK_REDIRECT_URI = "https://127.0.0.1:8000/connect/facebook/check";
    private static final String FACEBOOK_SCOPE = "email,public_profile";

    private final OAuth20Service googleService;
    private final OAuth20Service facebookService;

    public OAuthService() {
        // Initialisation du service OAuth pour Google
        googleService = new ServiceBuilder(GOOGLE_CLIENT_ID)
                .apiSecret(GOOGLE_CLIENT_SECRET)
                .defaultScope(GOOGLE_SCOPE)
                .callback(GOOGLE_REDIRECT_URI)
                .build(GoogleApi20.instance());

        // Initialisation du service OAuth pour Facebook
        facebookService = new ServiceBuilder(FACEBOOK_CLIENT_ID)
                .apiSecret(FACEBOOK_CLIENT_SECRET)
                .defaultScope(FACEBOOK_SCOPE)
                .callback(FACEBOOK_REDIRECT_URI)
                .build(FacebookApi.instance());
    }

    public String getGoogleAuthorizationUrl() {
        return googleService.getAuthorizationUrl();
    }

    public String getFacebookAuthorizationUrl() {
        return facebookService.getAuthorizationUrl();
    }

    public OAuth2AccessToken getGoogleAccessToken(String code) throws Exception {
        return googleService.getAccessToken(code);
    }

    public OAuth2AccessToken getFacebookAccessToken(String code) throws Exception {
        return facebookService.getAccessToken(code);
    }

    public JSONObject getGoogleUserInfo(OAuth2AccessToken accessToken) throws Exception {
        OAuthRequest request = new OAuthRequest(Verb.GET, "https://www.googleapis.com/oauth2/v3/userinfo");
        googleService.signRequest(accessToken, request);
        Response response = googleService.execute(request);
        return new JSONObject(response.getBody());
    }

    public JSONObject getFacebookUserInfo(OAuth2AccessToken accessToken) throws Exception {
        OAuthRequest request = new OAuthRequest(Verb.GET, "https://graph.facebook.com/me?fields=id,name,email");
        facebookService.signRequest(accessToken, request);
        Response response = facebookService.execute(request);
        return new JSONObject(response.getBody());
    }
}