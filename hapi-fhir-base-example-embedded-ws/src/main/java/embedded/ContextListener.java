package embedded;

import java.util.Map;

import jakarta.inject.Singleton;

import org.eclipse.jetty.ee10.servlets.CrossOriginFilter;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.servlet.GuiceServletContextListener;
import com.google.inject.servlet.ServletModule;

public class ContextListener extends GuiceServletContextListener {

	/**
	 * CORS settings equivalent to the defaults of the previously used
	 * (javax-only) org.ebaysf.web.cors.CORSFilter.
	 */
	private static final Map<String, String> CORS_PARAMS = Map.of(
			CrossOriginFilter.ALLOWED_ORIGINS_PARAM, "*",
			CrossOriginFilter.ALLOWED_METHODS_PARAM, "GET,POST,HEAD,OPTIONS",
			CrossOriginFilter.ALLOWED_HEADERS_PARAM,
			"Origin,Accept,X-Requested-With,Content-Type,Access-Control-Request-Method,Access-Control-Request-Headers",
			CrossOriginFilter.ALLOW_CREDENTIALS_PARAM, "true",
			CrossOriginFilter.PREFLIGHT_MAX_AGE_PARAM, "1800");

	@Override
	protected Injector getInjector() {

		return Guice.createInjector(new ServletModule() {

			@Override
			protected void configureServlets() {
				bind(CrossOriginFilter.class).in(Singleton.class);
				filter("/*").through(CrossOriginFilter.class, CORS_PARAMS);
				serve("/model/*").with(FhirRestfulServlet.class);
			}
		});
	}
}
