package me.michaeldick.sonosonedrive;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import javax.xml.ws.Endpoint;
import javax.xml.ws.Holder;
import javax.xml.ws.soap.SOAPFaultException;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import com.sonos.services._1.AppLinkInfo;
import com.sonos.services._1.DeviceAuthTokenResult;
import com.sonos.services._1.DeviceLinkCodeResult;
import com.sonos.services._1.GetExtendedMetadata;
import com.sonos.services._1.GetMediaMetadata;
import com.sonos.services._1.GetMetadata;
import com.sonos.services._1.LastUpdate;
import com.sonos.services._1.MediaList;
import com.sonos.services._1.Search;
import com.sonos.services._1_1.CustomFault;

import javax.xml.ws.soap.SOAPFaultException;

public class SonosServiceTest {

	private static final String PROPERTIES_FILENAME = "debug.properties";
	
	private static SonosService service;
	private static HttpTestServer server;
	
	private static Properties properties;
	
	@BeforeClass
	public static void init() throws Exception {
		properties = new Properties();
		InputStream in = null;
        try {	        	
            in = SonosServiceTest.class.getResourceAsStream("/" + PROPERTIES_FILENAME);
            properties.load(in);

        } catch (IOException e) {
            System.err.println("There was an error reading " + PROPERTIES_FILENAME + ": " + e.getCause()
                    + " : " + e.getMessage());
            System.exit(1);
        } finally {
        	in.close();
        }
        
        server = new HttpTestServer();
        server.start();	        	    
	}
	
	@AfterClass
	public static void destroy() throws Exception {
		server.stop();
	}
	
	@Before
	public void setupTest() {
		server.clearMockResponses();
		service = new SonosService(properties);
	}
	
	@Test
	public void testSonosService() {		
		new SonosService(properties);
	}

	@Ignore
	@Test
	public void testGetScrollIndices() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testAddToContainer() {
		fail("Not yet implemented");
	}
	
	@Ignore
	@Test
	public void testReportPlaySeconds() throws CustomFault {
		fail("Not yet implemented");		
	}

	@Ignore
	@Test
	public void testReportStatus() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testRateItem() throws CustomFault {
		fail("Not yet implemented");						
	}

	@Ignore
	@Test
	public void testReportAccountAction() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testGetExtendedMetadataText() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testRenameContainer() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testSetPlayedSeconds() throws CustomFault {
		fail("Not yet implemented");	
	}
	
	@Test
	public void testGetLastUpdate() throws CustomFault {
		server.setMockResponseData("{\r\n" + 
				"    \"@odata.context\": \"https://graph.microsoft.com/v1.0/$metadata#Collection(driveItem)\",\r\n" + 
				"    \"@odata.nextLink\": \"https://graph.microsoft.com/v1.0/drive/root/delta?expand=thumbnails&token=aTE09NjM3MjM3MTQ3NzUzMDA7SUQ9QTNFQzcyNTA3RTA4MzMyMyExMTc7TFI9NjM3MjM5NjYzMjEwNTA7RVA9MjA7U0k9NTk7RExFUD0wO0xJRD03NTQ4NztGRD1UcnVlO0JVPVRydWU7U0c9MTtTTz0yO1BJPTM\",\r\n" + 
				"    \"value\": [{\r\n" + 
				"            \"@odata.type\": \"#microsoft.graph.driveItem\",\r\n" + 
				"            \"createdDateTime\": \"2010-12-30T12:21:31.97Z\",\r\n" + 
				"            \"cTag\": \"adDpBM0VDNzI1MDdFMDgzMzIzITExNy42MzcyMzcxNDc3NTMwMDAwMDA\",\r\n" + 
				"            \"eTag\": \"aQTNFQzcyNTA3RTA4MzMyMyExMTcuMTg\",\r\n" + 
				"            \"id\": \"A3EC72507E083323!117\",\r\n" + 
				"            \"lastModifiedDateTime\": \"2020-04-28T23:52:55.3Z\",\r\n" + 
				"            \"name\": \"root\",\r\n" + 
				"            \"size\": 147504877866,\r\n" + 
				"            \"webUrl\": \"https://onedrive.live.com/?cid=a3ec72507e083323\",\r\n" + 
				"            \"createdBy\": {\r\n" + 
				"                \"user\": {\r\n" + 
				"                    \"displayName\": \"Michael Dick\",\r\n" + 
				"                    \"id\": \"a3ec72507e083323\"\r\n" + 
				"                }\r\n" + 
				"            },\r\n" + 
				"            \"lastModifiedBy\": {\r\n" + 
				"                \"user\": {\r\n" + 
				"                    \"displayName\": \"Michael Dick\",\r\n" + 
				"                    \"id\": \"a3ec72507e083323\"\r\n" + 
				"                }\r\n" + 
				"            },\r\n" + 
				"            \"parentReference\": {\r\n" + 
				"                \"driveId\": \"a3ec72507e083323\",\r\n" + 
				"                \"driveType\": \"personal\",\r\n" + 
				"                \"id\": \"A3EC72507E083323!0\",\r\n" + 
				"                \"path\": \"/drive/root:\"\r\n" + 
				"            },\r\n" + 
				"            \"fileSystemInfo\": {\r\n" + 
				"                \"createdDateTime\": \"2010-12-30T12:21:31.97Z\",\r\n" + 
				"                \"lastModifiedDateTime\": \"2013-11-04T06:58:49.31Z\"\r\n" + 
				"            },\r\n" + 
				"            \"folder\": {\r\n" + 
				"                \"childCount\": 0,\r\n" + 
				"                \"view\": {\r\n" + 
				"                    \"viewType\": \"thumbnails\",\r\n" + 
				"                    \"sortBy\": \"name\",\r\n" + 
				"                    \"sortOrder\": \"ascending\"\r\n" + 
				"                }\r\n" + 
				"            },\r\n" + 
				"            \"root\": {},\r\n" + 
				"            \"thumbnails\": []\r\n" + 
				"        }, {\r\n" + 
				"            \"@odata.type\": \"#microsoft.graph.driveItem\",\r\n" + 
				"            \"createdDateTime\": \"2020-04-22T00:52:26.333Z\",\r\n" + 
				"            \"cTag\": \"adDpBM0VDNzI1MDdFMDgzMzIzITc0NzQ3LjYzNzIzMzY1MjQxNjc3MDAwMA\",\r\n" + 
				"            \"eTag\": \"aQTNFQzcyNTA3RTA4MzMyMyE3NDc0Ny4w\",\r\n" + 
				"            \"id\": \"A3EC72507E083323!74747\",\r\n" + 
				"            \"lastModifiedDateTime\": \"2020-04-24T22:47:21.677Z\",\r\n" + 
				"            \"name\": \"Musik\",\r\n" + 
				"            \"size\": 36406375270,\r\n" + 
				"            \"webUrl\": \"https://1drv.ms/f/s!ACMzCH5QcuyjhMd7\",\r\n" + 
				"            \"createdBy\": {\r\n" + 
				"                \"application\": {\r\n" + 
				"                    \"id\": \"480728c5\"\r\n" + 
				"                },\r\n" + 
				"                \"device\": {\r\n" + 
				"                    \"id\": \"1840004a0ef879\"\r\n" + 
				"                },\r\n" + 
				"                \"user\": {\r\n" + 
				"                    \"displayName\": \"Michael Dick\",\r\n" + 
				"                    \"id\": \"a3ec72507e083323\"\r\n" + 
				"                },\r\n" + 
				"                \"oneDriveSync\": {\r\n" + 
				"                    \"@odata.type\": \"#microsoft.graph.identity\",\r\n" + 
				"                    \"id\": \"1defab8f-3134-4a12-b388-f3b42b633846\"\r\n" + 
				"                }\r\n" + 
				"            },\r\n" + 
				"            \"lastModifiedBy\": {\r\n" + 
				"                \"application\": {\r\n" + 
				"                    \"id\": \"480728c5\"\r\n" + 
				"                },\r\n" + 
				"                \"device\": {\r\n" + 
				"                    \"id\": \"1840004a0ef879\"\r\n" + 
				"                },\r\n" + 
				"                \"user\": {\r\n" + 
				"                    \"displayName\": \"Michael Dick\",\r\n" + 
				"                    \"id\": \"a3ec72507e083323\"\r\n" + 
				"                },\r\n" + 
				"                \"oneDriveSync\": {\r\n" + 
				"                    \"@odata.type\": \"#microsoft.graph.identity\",\r\n" + 
				"                    \"id\": \"1defab8f-3134-4a12-b388-f3b42b633846\"\r\n" + 
				"                }\r\n" + 
				"            },\r\n" + 
				"            \"parentReference\": {\r\n" + 
				"                \"driveId\": \"a3ec72507e083323\",\r\n" + 
				"                \"driveType\": \"personal\",\r\n" + 
				"                \"id\": \"A3EC72507E083323!117\",\r\n" + 
				"                \"name\": \"root:\",\r\n" + 
				"                \"path\": \"/drive/root:\"\r\n" + 
				"            },\r\n" + 
				"            \"fileSystemInfo\": {\r\n" + 
				"                \"createdDateTime\": \"2020-04-22T00:38:28Z\",\r\n" + 
				"                \"lastModifiedDateTime\": \"2020-04-22T00:40:17Z\"\r\n" + 
				"            },\r\n" + 
				"            \"folder\": {\r\n" + 
				"                \"childCount\": 0,\r\n" + 
				"                \"view\": {\r\n" + 
				"                    \"viewType\": \"thumbnails\",\r\n" + 
				"                    \"sortBy\": \"name\",\r\n" + 
				"                    \"sortOrder\": \"ascending\"\r\n" + 
				"                }\r\n" + 
				"            },\r\n" + 
				"            \"thumbnails\": []\r\n" + 
				"        }]}");
		
		LastUpdate response = service.getLastUpdate();
		
		assertEquals("2020-04-28T23:52:55.3Z", response.getCatalog());
	}
	
	/** Without a SAAJ implementation on the classpath no Sonos fault can be sent. */
	@Test
	public void testSoapFault() throws CustomFault {
		Properties noDebug = new Properties();
		noDebug.putAll(properties);
		noDebug.setProperty("SETDEBUG", "false");
		try {
			new SonosService(noDebug).getLastUpdate();
			fail("Expected a SOAP fault");
		} catch (SOAPFaultException e) {
			assertEquals(SonosService.SESSION_INVALID, e.getFault().getFaultString());
		}
	}

	@Test
	public void testGetDeviceLinkCode() throws CustomFault {
		server.setMockResponseData("{\r\n" + 				
				"    \"user_code\": \"[theusercode]\",\r\n" + 
				"    \"device_code\": \"[thedevicecode]\",\r\n" + 
				"    \"verification_uri\": \"[verificationuri]\"\r\n" + 
				"}");
		
		DeviceLinkCodeResult response = service.getDeviceLinkCode("MyTestHousehold");		
		assertEquals("[theusercode]", response.getLinkCode());
		assertEquals("[thedevicecode]", response.getLinkDeviceId());
		assertEquals("[verificationuri]", response.getRegUrl());
	}

	@Ignore
	@Test
	public void testDeleteItem() {
		fail("Not yet implemented");
	}

	@Test
	public void testGetDeviceAuthToken() throws CustomFault {
		server.setMockResponseData("{\r\n" + 
				"    \"token_type\": \"Bearer\",\r\n" + 
				"    \"scope\": \"User.Read profile openid email\",\r\n" + 
				"    \"expires_in\": 3599,\r\n" + 
				"    \"access_token\": \"[accesstoken]\",\r\n" + 
				"    \"refresh_token\": \"[refreshtoken]\",\r\n" + 
				"    \"id_token\": \"eyJ0eXAiOiJKV1QiLCJhbGciOiJub25lIn0.eyJhdWQiOiIyZDRkMTFhMi1mODE0LTQ2YTctOD...\"\r\n" + 
				"}");
		
		
		DeviceAuthTokenResult response = service.getDeviceAuthToken("MyTestHousehold", "code", "deviceId", "callback");
		
		assertEquals("[accesstoken]|rt|[refreshtoken]", response.getAuthToken());
		assertEquals("[refreshtoken]", response.getPrivateKey());
		}

	@Ignore
	@Test
	public void testCreateContainer() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testReorderContainer() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testGetStreamingMetadata() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testGetMediaURI() throws CustomFault {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testGetMediaMetadata() throws CustomFault {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testGetMetadata() throws CustomFault {
		fail("Not yet implemented");
	}

	@Ignore
	@Test	
	public void testGetSessionId() throws CustomFault {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testGetContentKey() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testRemoveFromContainer() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testDeleteContainer() {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testReportPlayStatus() throws CustomFault {
		fail("Not yet implemented");
	}

	@Ignore
	@Test
	public void testCreateItem() {
		fail("Not yet implemented");
	}
	
	@Ignore
	@Test
	public void testSearch() throws CustomFault {	
		fail("Not yet implemented");				
	}

	private static final String TOKEN_RESPONSE = "{\"access_token\": \"[newtoken]\", \"refresh_token\": \"[newrefresh]\"}";

	@Test
	public void testGetAppLink() throws CustomFault {
		server.setMockResponse("devicecode", 200, "{\"user_code\": \"ABCD1234\", \"device_code\": \"[thedevicecode]\", \"verification_uri\": \"https://microsoft.com/devicelogin\"}");

		AppLinkInfo info = service.getAppLink("MyTestHousehold", "hw", "os", "app", "callback").getAuthorizeAccount();

		assertEquals("SIGN_IN", info.getAppUrlStringId());
		assertNull(info.getAppUrl());
		assertEquals("https://microsoft.com/devicelogin", info.getDeviceLink().getRegUrl());
		assertEquals("ABCD1234", info.getDeviceLink().getLinkCode());
		assertEquals("[thedevicecode]", info.getDeviceLink().getLinkDeviceId());
		assertTrue(info.getDeviceLink().isShowLinkCode());
	}

	private static String pollFault(String error) throws CustomFault {
		server.setMockResponse("token", 400, "{\"error\": \"" + error + "\"}");
		try {
			service.getDeviceAuthToken("MyTestHousehold", "code", "deviceId", "callback");
		} catch (SOAPFaultException e) {
			return e.getFault().getFaultString();
		}
		return null;
	}

	@Test
	public void testGetDeviceAuthTokenPolling() throws CustomFault {
		assertEquals(SonosService.NOT_LINKED_RETRY, pollFault("authorization_pending"));
		assertEquals(SonosService.NOT_LINKED_RETRY, pollFault("slow_down"));
		assertEquals(SonosService.NOT_LINKED_FAILURE, pollFault("authorization_declined"));
		assertEquals(SonosService.NOT_LINKED_FAILURE, pollFault("expired_token"));
	}

	@Test
	public void testRefreshAuthToken() throws CustomFault {
		server.setMockResponse("token", 200, TOKEN_RESPONSE);

		DeviceAuthTokenResult response = service.refreshAuthToken();

		assertEquals("[newtoken]|rt|[newrefresh]", response.getAuthToken());
		assertEquals("[newrefresh]", response.getPrivateKey());
	}

	private static HttpResponse<String> browse(String url, String token, String key) throws Exception {
		return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(url))
				.header("Content-Type", "text/xml; charset=utf-8")
				.POST(HttpRequest.BodyPublishers.ofString("<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns=\"http://www.sonos.com/Services/1.1\">"
						+ "<s:Header><credentials><loginToken><token>" + token + "</token>" + key + "<householdId>h</householdId></loginToken></credentials></s:Header>"
						+ "<s:Body><getMetadata><id>root</id><index>0</index><count>100</count></getMetadata></s:Body></s:Envelope>")).build(), HttpResponse.BodyHandlers.ofString());
	}

	private static MediaList folder(int index, int count) throws CustomFault {
		GetMetadata request = new GetMetadata();
		request.setId("folder:DIR!2");
		request.setIndex(index);
		request.setCount(count);
		return service.getMetadata(request).getGetMetadataResult();
	}

	/** Mocks a folder like OneDrive does: no total, and at most maxPage items at once. */
	private static void mockFolder(int size, int maxPage) {
		server.setMockResponse("items/DIR!2", 200, "{\"id\": \"DIR!2\", \"name\": \"My Folder\", \"folder\": {\"childCount\": " + size + "}}");
		server.setMockResponse("items/DIR!2/children", 200, request -> {
			String token = request.getParameter("$skipToken");
			int start = token == null ? 0 : Integer.parseInt(token.substring(0, token.length() - 1));
			int end = Math.min(size, start + Math.min(maxPage, request.getParameter("top") == null ? 200 : Integer.parseInt(request.getParameter("top"))));
			StringBuilder items = new StringBuilder();
			for (int i = start; i < end; i++) {
				// Item 5 has no type, like a personal vault
				items.append(i > start ? "," : "").append("{\"id\": \"" + i + "\", \"name\": \"n" + i + "\"" + (i == 5 ? "" : ", \"folder\": {\"childCount\": 1}") + "}");
			}
			return "{\"value\": [" + items + "]" + (end < size ? ", \"@odata.nextLink\": \"https://graph/children?$top=1&$skiptoken=" + end + "%3D\"" : "") + "}";
		});
	}

	@Test
	public void testLongFolder() throws CustomFault {
		for (int maxPage : new int[] {200, 1000}) {
			for (int size : new int[] {100, 101, 250, 630}) {
				mockFolder(size, maxPage);
				List<String> titles = new ArrayList<>();
				while (titles.size() < size) {
					MediaList page = folder(titles.size(), 100);
					assertEquals(titles.size(), page.getIndex());
					assertEquals(page.getCount(), page.getMediaCollectionOrMediaMetadata().size());
					if (size == 100) {
						// Everything fits on one page, items without a type are left out
						assertEquals(99, page.getCount());
						assertEquals(99, page.getTotal());
						break;
					}
					assertEquals(Math.min(100, size - titles.size()), page.getCount());
					assertEquals(size, page.getTotal());
					page.getMediaCollectionOrMediaMetadata().forEach(m -> titles.add(m.getTitle()));
				}
				for (int i = 0; i < titles.size(); i++) {
					assertEquals("n" + i, titles.get(i));
				}
				assertEquals(0, folder(size, 100).getCount());
			}
		}
		MediaList second = folder(1, 1);
		assertEquals(1, second.getCount());
		assertEquals("n1", second.getMediaCollectionOrMediaMetadata().get(0).getTitle());
		// Never more than Sonos supports
		assertEquals(100, folder(0, 500).getCount());
	}

	private static String item(String id, String parentPath, String name, String type) {
		return "{\"id\": \"" + id + "\", \"name\": \"" + name + "\", \"parentReference\": {\"path\": \"" + parentPath + "\"}, " + type + "}";
	}

	private static String faultOf(ThrowingRunnable call) {
		return assertThrows(SOAPFaultException.class, call).getFault().getFaultString();
	}

	@Test
	public void testMusicFolder() throws Exception {
		Properties restricted = new Properties();
		restricted.putAll(properties);
		restricted.setProperty("MUSIC_FOLDER", "/Kids/Daniel Tiger/");
		service = new SonosService(restricted);
		String song = "\"file\": {\"mimeType\": \"audio/mpeg\"}, \"audio\": {}, \"@microsoft.graph.downloadUrl\": \"https://song\"";
		String dir = "\"folder\": {\"childCount\": 1}";
		String list = "{\"value\": [" + item("S1", "/drives/1/root:/kids/daniel%20tiger", "a.mp3", song) + "]}";
		server.setMockResponse("/me/drive/root/children", 500, "{}");
		server.setMockResponse("/me/drive/root:/Kids/Daniel Tiger:/children", 200, list);
		server.setMockResponse("/me/drive/root:/Kids/Daniel Tiger:/search(q='a')", 200, list);
		server.setMockResponse("/me/drive/root/delta", 200, "{\"value\": [{\"lastModifiedDateTime\": \"2026-01-01\"}]}");
		server.setMockResponse("items/S1", 200, item("S1", "/drives/1/root:/kids/daniel%20tiger", "a.mp3", song));
		server.setMockResponse("items/SUB", 200, item("SUB", "/drive/root:/Kids/Daniel Tiger/Season 1", "Disc 1", dir));
		server.setMockResponse("items/SUB/children", 200, list);
		server.setMockResponse("/me/drive/root:/Kids/Daniel Tiger", 200, item("DT", "/drive/root:/Kids", "Daniel Tiger", dir));
		server.setMockResponse("items/DT", 200, item("DT", "/drive/root:/Kids", "Daniel Tiger", dir));
		server.setMockResponse("items/DT/children", 200, list);
		server.setMockResponse("items/PERCENT", 200, item("PERCENT", "/drive/root:/Kids/Daniel Tiger/100% Hits", "d.mp3", song));
		server.setMockResponse("items/OTHER", 200, item("OTHER", "/drive/root:/Kids", "b.mp3", song));
		server.setMockResponse("items/ALIKE", 200, item("ALIKE", "/drive/root:/Kids", "Daniel Tiger 2", dir));
		server.setMockResponse("items/ALIKE/children", 200, list);
		server.setMockResponse("items/NOPATH", 200, "{\"id\": \"NOPATH\", \"name\": \"c.mp3\", " + song + "}");

		// Browsing starts in the folder
		GetMetadata root = new GetMetadata();
		root.setId("root");
		root.setCount(100);
		// There is a song in it, which the app does not show on the first page
		MediaList first = service.getMetadata(root).getGetMetadataResult();
		assertEquals(1, first.getCount());
		assertEquals(1, first.getTotal());
		assertEquals("folder:DT", first.getMediaCollectionOrMediaMetadata().get(0).getId());
		assertEquals("Daniel Tiger", first.getMediaCollectionOrMediaMetadata().get(0).getTitle());
		root.setId("folder:DT");
		assertEquals("a.mp3", service.getMetadata(root).getGetMetadataResult().getMediaCollectionOrMediaMetadata().get(0).getTitle());
		// Only folders can be shown directly
		server.setMockResponse("/me/drive/root:/Kids/Daniel Tiger:/children", 200, "{\"value\": [" + item("SUB", "/drive/root:/Kids/Daniel Tiger", "Disc 1", dir) + "]}");
		root.setId("root");
		assertEquals("folder:SUB", service.getMetadata(root).getGetMetadataResult().getMediaCollectionOrMediaMetadata().get(0).getId());
		Search search = new Search();
		search.setTerm("a");
		search.setCount(100);
		assertEquals(1, service.search(search).getSearchResult().getCount());
		assertTrue(service.getLastUpdate().getCatalog().startsWith("2026-01-01 "));

		GetMetadata sub = new GetMetadata();
		sub.setId("folder:SUB");
		sub.setCount(100);
		assertEquals(1, service.getMetadata(sub).getGetMetadataResult().getCount());
		assertEquals("https://song", mediaUri("S1"));
		assertEquals("https://song", mediaUri("PERCENT"));

		// Items outside the folder
		sub.setId("folder:ALIKE");
		assertEquals(SonosService.ITEM_NOT_FOUND, faultOf(() -> service.getMetadata(sub)));
		for (String id : new String[] {"OTHER", "NOPATH"}) {
			assertEquals(SonosService.ITEM_NOT_FOUND, faultOf(() -> mediaUri(id)));
			GetMediaMetadata metadata = new GetMediaMetadata();
			metadata.setId(id);
			assertEquals(SonosService.ITEM_NOT_FOUND, faultOf(() -> service.getMediaMetadata(metadata)));
			GetExtendedMetadata extended = new GetExtendedMetadata();
			extended.setId(id);
			assertEquals(SonosService.ITEM_NOT_FOUND, faultOf(() -> service.getExtendedMetadata(extended)));
		}

		// Everything is allowed without the setting
		restricted.setProperty("MUSIC_FOLDER", " / ");
		service = new SonosService(restricted);
		assertEquals("https://song", mediaUri("OTHER"));
		assertEquals("2026-01-01", service.getLastUpdate().getCatalog());
	}

	private static String mediaUri(String id) throws CustomFault {
		Holder<String> uri = new Holder<>();
		service.getMediaURI(id, null, null, null, uri, null, null, null, null, null, null);
		return uri.value;
	}

	/** The Sonos app sends the auth token without the private key. */
	@Test
	public void testBrowseWithoutPrivateKey() throws Exception {
		Properties real = new Properties();
		real.putAll(properties);
		real.setProperty("SETDEBUG", "false");
		String url = "http://localhost:50037/soap";
		Endpoint endpoint = Endpoint.publish(url, new SonosService(real));
		try {
			server.setMockResponse("token", 200, TOKEN_RESPONSE);
			server.setMockResponse("children", 401, "{}");
			for (String key : new String[] {"", "<key/>"}) {
				String expired = browse(url, "old|rt|myrefresh", key).body();
				assertTrue(expired, expired.contains("Client.TokenRefreshRequired</faultcode>"));
				assertTrue(expired, expired.contains("[newtoken]|rt|[newrefresh]<"));
				assertTrue(server.getRequestBody(), server.getRequestBody().contains("refresh_token=myrefresh&"));
			}
			browse(url, "old|rt|myrefresh", "<key>mykey</key>");
			assertTrue(server.getRequestBody(), server.getRequestBody().contains("refresh_token=mykey&"));

			// Accounts added before the refresh token was part of the auth token
			String old = browse(url, "old", "").body();
			assertTrue(old, old.contains("Client.AuthTokenExpired</faultcode>"));

			server.setMockResponse("children", 200, "{\"value\": [{\"id\": \"DIR!2\", \"name\": \"My Folder\", \"folder\": {\"childCount\": 3}}]}");
			String list = browse(url, "[newtoken]|rt|[newrefresh]", "").body();
			assertTrue(list, list.contains("<title>My Folder</title>"));
			assertEquals("Bearer [newtoken]", server.getAuthorization());
		} finally {
			endpoint.stop();
			new SonosService(properties);
		}
	}

	@Test
	public void testUserInfoInAuthToken() throws Exception {
		server.setMockResponse("token", 200, TOKEN_RESPONSE);
		server.setMockResponse("/me", 200, "{\"id\": \"abc\", \"displayName\": \"My Name\"}");
		String url = "http://localhost:50037/soap";
		String call = "<getDeviceAuthToken xmlns=\"http://www.sonos.com/Services/1.1\"><householdId>h</householdId><linkCode>c</linkCode><linkDeviceId>d</linkDeviceId></getDeviceAuthToken>";
		Endpoint endpoint = Endpoint.publish(url, service);
		try {
			String body = soapCall(url, call).body();
			assertTrue(body, body.contains("<authToken>[newtoken]|rt|[newrefresh]</authToken><privateKey>[newrefresh]</privateKey><userInfo><userIdHashCode>ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad</userIdHashCode></userInfo></getDeviceAuthTokenResult>"));

			// Signing in must not depend on the user info
			server.setMockResponse("/me", 503, "{}");
			HttpResponse<String> without = soapCall(url, call);
			assertEquals(200, without.statusCode());
			assertTrue(without.body(), without.body().contains("<privateKey>[newrefresh]</privateKey></getDeviceAuthTokenResult>"));
		} finally {
			endpoint.stop();
		}
	}

	private static HttpResponse<String> soapCall(String url, String body) throws Exception {
		String envelope = "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body>" + body + "</s:Body></s:Envelope>";
		return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(url))
				.header("Content-Type", "text/xml; charset=utf-8")
				.POST(HttpRequest.BodyPublishers.ofString(envelope)).build(), HttpResponse.BodyHandlers.ofString());
	}

	/** Checks the XML Sonos actually receives. */
	@Test
	public void testSoapFaultsOnTheWire() throws Exception {
		String url = "http://localhost:50037/soap";
		String ns = " xmlns=\"http://www.sonos.com/Services/1.1\"";
		server.setMockResponse("delta", 401, "{}");
		server.setMockResponse("token", 200, TOKEN_RESPONSE);
		Endpoint endpoint = Endpoint.publish(url, service);
		try {
			HttpResponse<String> refresh = soapCall(url, "<getLastUpdate" + ns + "/>");
			assertEquals(500, refresh.statusCode());
			assertTrue(refresh.body(), refresh.body().contains("Client.TokenRefreshRequired</faultcode>"));
			assertTrue(refresh.body(), refresh.body().matches("(?s).*<ns:refreshAuthTokenResult xmlns:ns=\"http://www.sonos.com/Services/1.1\">\\s*<ns:authToken>\\[newtoken\\]\\|rt\\|\\[newrefresh\\]</ns:authToken>\\s*<ns:privateKey>\\[newrefresh\\]</ns:privateKey>.*"));

			server.setMockResponse("token", 400, "{\"error\": \"authorization_pending\"}");
			HttpResponse<String> retry = soapCall(url, "<getDeviceAuthToken" + ns + "><householdId>h</householdId><linkCode>c</linkCode><linkDeviceId>d</linkDeviceId></getDeviceAuthToken>");
			assertEquals(500, retry.statusCode());
			assertTrue(retry.body(), retry.body().contains("Client.NOT_LINKED_RETRY</faultcode>"));
			assertTrue(retry.body(), retry.body().contains("<ExceptionInfo>NOT_LINKED_RETRY</ExceptionInfo><SonosError>5</SonosError>"));
		} finally {
			endpoint.stop();
		}
	}

	@Test
	public void testGetExtendedMetadata() throws Exception {
		String url = "http://localhost:50037/soap";
		server.setMockResponse("items/SONG!1", 200, "{\"id\": \"SONG!1\", \"name\": \"a.mp3\", \"file\": {\"mimeType\": \"audio/mpeg\"}, \"audio\": {\"title\": \"My Song\", \"artist\": \"My Artist\", \"duration\": 61000}}");
		server.setMockResponse("items/DIR!2", 200, "{\"id\": \"DIR!2\", \"name\": \"My Folder\", \"folder\": {\"childCount\": 3}}");
		server.setMockResponse("items/LINK!3", 200, "{\"id\": \"LINK!3\", \"name\": \"a.url\"}");
		server.setMockResponse("items/GONE!4", 404, "{}");
		Endpoint endpoint = Endpoint.publish(url, service);
		try {
			String song = extendedMetadata(url, "SONG!1");
			assertTrue(song, song.contains("<getExtendedMetadataResult><mediaMetadata><id>SONG!1</id><itemType>track</itemType>"));
			assertTrue(song, song.contains("<title>My Song</title>") && song.contains("<artist>My Artist</artist>") && song.contains("<duration>61</duration>"));
			String prefixed = extendedMetadata(url, "audio:SONG!1");
			assertTrue(prefixed, prefixed.contains("<mediaMetadata><id>audio:SONG!1</id>"));
			String folder = extendedMetadata(url, "folder:DIR!2");
			assertTrue(folder, folder.contains("<getExtendedMetadataResult><mediaCollection><id>folder:DIR!2</id><itemType>collection</itemType>"));
			assertTrue(folder, folder.contains("<title>My Folder</title>"));
			String root = extendedMetadata(url, "root");
			assertTrue(root, root.contains("<mediaCollection><id>root</id>"));
			assertTrue(extendedMetadata(url, "LINK!3").contains("Client.ItemNotFound</faultcode>"));
			assertTrue(extendedMetadata(url, "GONE!4").contains("Client.ItemNotFound</faultcode>"));
		} finally {
			endpoint.stop();
		}
	}

	private static String extendedMetadata(String url, String id) throws Exception {
		return soapCall(url, "<getExtendedMetadata xmlns=\"http://www.sonos.com/Services/1.1\"><id>" + id + "</id></getExtendedMetadata>").body();
	}

	@Test
	public void testGetUserInfo() throws Exception {
		server.setMockResponse("/me", 200, "{\"id\": \"abc\", \"displayName\": \"My Name\"}");
		String url = "http://localhost:50037/soap";
		Endpoint endpoint = Endpoint.publish(url, service);
		try {
			String body = soapCall(url, "<getUserInfo xmlns=\"http://www.sonos.com/Services/1.1\"/>").body();
			assertTrue(body, body.contains("<getUserInfoResult><userIdHashCode>ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad</userIdHashCode></getUserInfoResult>"));
		} finally {
			endpoint.stop();
		}
	}
}
