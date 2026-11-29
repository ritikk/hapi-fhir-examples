package embedded.example;

import java.util.Map;

import jakarta.inject.Singleton;
import jakarta.servlet.ServletContextEvent;

import org.eclipse.jetty.ee10.servlets.CrossOriginFilter;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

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

	static String username;
	static String password; 
	static String serverAddress;

	@Override
	public void contextInitialized(ServletContextEvent servletContextEvent) {
		super.contextInitialized(servletContextEvent);

		username = servletContextEvent.getServletContext().getInitParameter("username") != null
				? servletContextEvent.getServletContext().getInitParameter("username")
				: null;
		password = servletContextEvent.getServletContext().getInitParameter("password") != null
				? servletContextEvent.getServletContext().getInitParameter("password")
				: null;
		serverAddress = servletContextEvent.getServletContext().getInitParameter("serverAddress") != null
				? servletContextEvent.getServletContext().getInitParameter("serverAddress")
				: null;
	}

	@Override
	protected Injector getInjector() {
		return Guice.createInjector(new ServletModule() {

			@Override
			protected void configureServlets() {

				AnnotationConfigWebApplicationContext webApp = new AnnotationConfigWebApplicationContext();
				webApp.setConfigLocation(FhirTesterConfig.class.getName());
				serve("/*").with(new DispatcherServlet(webApp));
				bind(CrossOriginFilter.class).in(Singleton.class);
				filter("/*").through(CrossOriginFilter.class, CORS_PARAMS);
			}
		});
	}
}