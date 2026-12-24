package me.michaeldick.sonosonedrive;

import static javax.servlet.http.HttpServletResponse.SC_OK;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import javax.servlet.ServletException;
import javax.servlet.http.*;

import org.apache.cxf.helpers.IOUtils;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.AbstractHandler;

public class HttpTestServer {
	public static int HTTP_PORT = 50036;
    
    private Server _server;
    private String _responseBody;
    private String _requestBody;
    private String _authorization;
    private String _mockResponseData;
    private final Map<String, Object[]> _mockByPath = new ConcurrentHashMap<>();
 
    public HttpTestServer(int port) {
    	HTTP_PORT = port;
    }
    
    public HttpTestServer() {
    }
     
    public HttpTestServer(String mockData) {
        setMockResponseData(mockData);
    }
     
    public void start() throws Exception {
        configureServer();
        startServer();
    }
 
    private void startServer() throws Exception {
        _server.start();
    }
 
    protected void configureServer() {
        _server = new Server(HTTP_PORT);
        _server.setHandler(getMockHandler());
    }
 
    /**
     * Creates an {@link AbstractHandler handler} returning an arbitrary String as a response.
     * 
     * @return never <code>null</code>.
     */
    public Handler getMockHandler() {
        Handler handler = new AbstractHandler() {          
            @SuppressWarnings("unchecked")
            public void handle(String target, Request baseRequest, HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {               
                Object[] mock = _mockByPath.entrySet().stream()
                		.filter(e -> target.endsWith(e.getKey())).map(Map.Entry::getValue).findFirst()
                		.orElse(new Object[] {SC_OK, getMockResponseData()});
                if(mock[1] instanceof Function) {
                	mock = new Object[] {mock[0], ((Function<HttpServletRequest, String>) mock[1]).apply(request)};
                }
                setResponseBody((String) mock[1]);
                setRequestBody(IOUtils.toString(baseRequest.getInputStream()));
                _authorization = request.getHeader("Authorization");
                response.setStatus((Integer) mock[0]);
                response.setContentType("application/json");
                response.getWriter().write(getResponseBody());
                baseRequest.setHandled(true);
            }
        };
        return handler;
    }
 
    public void stop() throws Exception {
        _server.stop();
    }
 
    public void setResponseBody(String responseBody) {
        _responseBody = responseBody;
    }
 
    public String getResponseBody() {
        return _responseBody;
    }
 
    public void setRequestBody(String requestBody) {
        _requestBody = requestBody;
    }
 
    public void setMockResponse(String path, int status, Function<HttpServletRequest, String> response) {
        _mockByPath.put(path, new Object[] {status, response});
    }
 
    public String getAuthorization() {
        return _authorization;
    }
 
    public String getRequestBody() {
        return _requestBody;
    }
     
    public static void main(String[] args) {
        HttpTestServer server = new HttpTestServer();
        server.setMockResponseData("<xml><testdata>hello, world</testdata></xml>");
        try {
            server.start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
 
    public void setMockResponseData(String mockResponseData) {
        _mockResponseData = mockResponseData;
    }
 
    /** Overrides status and body for request paths ending in the given suffix. */
    public void setMockResponse(String pathSuffix, int status, String body) {
        _mockByPath.put(pathSuffix, new Object[] {status, body});
    }

    public void clearMockResponses() {
        _mockByPath.clear();
    }

    public String getMockResponseData() {
        return _mockResponseData;
    }
     
    protected Server getServer() {
        return _server;
    }
}
