package facultyportal;

import java.io.File;
import java.nio.file.Path;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.loader.WebappLoader;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.tomcat.util.http.Rfc6265CookieProcessor;

/** Runs the portal in an embedded Tomcat 11, straight from src/main/webapp and target/classes. */
public final class TestServer implements AutoCloseable {
    private final Tomcat tomcat;
    private final int port;
    private Context context;

    public TestServer(int port, String dbUrl, String dbUser, String dbPassword) throws Exception {
        System.setProperty("FP_DB_URL", dbUrl);
        System.setProperty("FP_DB_USER", dbUser);
        System.setProperty("FP_DB_PASSWORD", dbPassword);
        Path base = Path.of("target", "tomcat").toAbsolutePath();
        base.toFile().mkdirs();
        tomcat = new Tomcat();
        tomcat.setBaseDir(base.toString());
        Connector connector = new Connector();
        connector.setPort(port);
        connector.setProperty("address", "127.0.0.1");
        tomcat.setConnector(connector);
        tomcat.getHost().setAppBase(base.toString());
        Context context = tomcat.addWebapp("", new File("src/main/webapp").getAbsolutePath());
        Rfc6265CookieProcessor cookies = new Rfc6265CookieProcessor();
        cookies.setSameSiteCookies("lax");
        context.setCookieProcessor(cookies);
        WebResourceRoot resources = new StandardRoot(context);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        context.setResources(resources);
        // Test classes and the app share one class path here, so load everything from it.
        WebappLoader loader = new WebappLoader();
        loader.setDelegate(true);
        context.setLoader(loader);
        tomcat.start();
        if (!context.getState().isAvailable()) {
            tomcat.stop();
            throw new IllegalStateException("The portal failed to start; see the log above");
        }
        this.port = connector.getLocalPort();
        this.context = context;
    }

    /** Each test starts with no failed sign-ins remembered. */
    public void forgetFailedSignIns() {
        facultyportal.web.App.from(context.getServletContext()).throttle().clear();
    }

    public String url(String path) {
        return "http://127.0.0.1:" + port + path;
    }

    @Override
    public void close() throws Exception {
        tomcat.stop();
        tomcat.destroy();
    }
}
