package me.michaeldick.sonosonedrive;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.Resource;
import javax.jws.WebService;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Form;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.namespace.QName;
import javax.xml.soap.Detail;
import javax.xml.soap.SOAPConstants;
import javax.xml.soap.SOAPElement;
import javax.xml.soap.SOAPFactory;
import javax.xml.soap.SOAPFault;
import javax.xml.ws.Holder;
import javax.xml.ws.WebServiceContext;
import javax.xml.ws.handler.MessageContext;
import javax.xml.ws.soap.SOAPFaultException;

import org.apache.cxf.headers.Header;
import org.apache.cxf.helpers.CastUtils;
import org.apache.cxf.jaxb.JAXBDataBinding;
import org.apache.cxf.jaxws.context.WrappedMessageContext;
import org.apache.cxf.message.Message;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Node;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mixpanel.mixpanelapi.ClientDelivery;
import com.mixpanel.mixpanelapi.MessageBuilder;
import com.mixpanel.mixpanelapi.MixpanelAPI;
import com.sonos.services._1.AbstractMedia;
import com.sonos.services._1.AddToContainerResult;
import com.sonos.services._1.AlbumArtUrl;
import com.sonos.services._1.AppLinkInfo;
import com.sonos.services._1.AppLinkResult;
import com.sonos.services._1.ContentKey;
import com.sonos.services._1.CreateContainerResult;
import com.sonos.services._1.Credentials;
import com.sonos.services._1.DeleteContainerResult;
import com.sonos.services._1.DeviceAuthTokenResult;
import com.sonos.services._1.DeviceLinkCodeResult;
import com.sonos.services._1.EncryptionContext;
import com.sonos.services._1.ExtendedMetadata;
import com.sonos.services._1.GetExtendedMetadata;
import com.sonos.services._1.GetExtendedMetadataResponse;
import com.sonos.services._1.GetExtendedMetadataText;
import com.sonos.services._1.GetExtendedMetadataTextResponse;
import com.sonos.services._1.GetMediaMetadata;
import com.sonos.services._1.GetMediaMetadataResponse;
import com.sonos.services._1.GetMetadata;
import com.sonos.services._1.GetMetadataResponse;
import com.sonos.services._1.GetSessionId;
import com.sonos.services._1.GetSessionIdResponse;
import com.sonos.services._1.HttpHeaders;
import com.sonos.services._1.ItemType;
import com.sonos.services._1.LastUpdate;
import com.sonos.services._1.LoginToken;
import com.sonos.services._1.MediaCollection;
import com.sonos.services._1.MediaList;
import com.sonos.services._1.MediaMetadata;
import com.sonos.services._1.MediaUriAction;
import com.sonos.services._1.PositionInformation;
import com.sonos.services._1.RateItem;
import com.sonos.services._1.RateItemResponse;
import com.sonos.services._1.RemoveFromContainerResult;
import com.sonos.services._1.RenameContainerResult;
import com.sonos.services._1.ReorderContainerResult;
import com.sonos.services._1.ReportPlaySecondsResult;
import com.sonos.services._1.Search;
import com.sonos.services._1.SearchResponse;
import com.sonos.services._1.TrackMetadata;
import com.sonos.services._1.UserInfo;
import com.sonos.services._1_1.CustomFault;
import com.sonos.services._1_1.SonosSoap;

import me.michaeldick.sonosonedrive.model.*;

@WebService
public class SonosService implements SonosSoap {

	public static String GRAPH_CLIENT_ID = "";		
	
	public static String MIXPANEL_PROJECT_TOKEN = "";

	public static final String PROGRAM = "program";
    public static final String DEFAULT = "default";
    public static final String FOLDER = "folder";
    public static final String FILE = "file";
    public static final String AUDIO = "audio"; 
    public static final String FILES = "files";
    
    private static final String SONOS_NAMESPACE = "http://www.sonos.com/Services/1.1";

    // Error codes
    public static final String SESSION_INVALID = "Client.SessionIdInvalid";
    public static final String LOGIN_INVALID = "Client.LoginInvalid";
    public static final String SERVICE_UNKNOWN_ERROR = "Client.ServiceUnknownError";
    public static final String SERVICE_UNAVAILABLE = "Client.ServiceUnavailable";
    public static final String ITEM_NOT_FOUND = "Client.ItemNotFound"; 
    public static final String TOKEN_REFRESH_REQUIRED = "Client.TokenRefreshRequired";
    public static final String AUTH_TOKEN_EXPIRED = "Client.AuthTokenExpired";
    public static final String NOT_LINKED_RETRY = "Client.NOT_LINKED_RETRY";
    public static final String NOT_LINKED_FAILURE = "Client.NOT_LINKED_FAILURE";

    private static final String AUTH_API_URI_DEFAULT = "https://login.microsoftonline.com/common/oauth2/v2.0/"; 
    private static final String GRAPH_API_URI_DEFAULT = "https://graph.microsoft.com/v1.0/";
    private static final String USER_PROFILE = "me";
    private static final String DRIVE_ROOT = "/me/drive/root";
    private static final String DRIVE_APPFOLDER = "/drive/special/approot";
    
    private static final int CAN_PLAY_COUNT = 100;
    
    // Largest page Sonos supports
    private static final int MAX_PAGE_SIZE = 100;
    private static final Pattern SKIP_TOKEN = Pattern.compile("(?:\\$|%24)skiptoken=([^&]+)", Pattern.CASE_INSENSITIVE);
    
    // Limit for the auth token set by Sonos
    private static final int MAX_TOKEN_LENGTH = 2048;
    private static final String REFRESH_TOKEN_SEPARATOR = "|rt|";
    
    private static String AUTH_API_URI;
    private static String GRAPH_API_URI;
    private static boolean isDebug = false;
    // Folder to show instead of the whole OneDrive, e.g. "Music/Kids". Null shows everything.
    private static String MUSIC_FOLDER;
        
    // Disable severe log message for SoapFault
    private static java.util.logging.Logger COM_ROOT_LOGGER = java.util.logging.Logger.getLogger("com.sun.xml.internal.messaging.saaj.soap.ver1_1");
    private static Logger logger = LoggerFactory.getLogger(SonosService.class);
    private static MessageBuilder messageBuilder;
    
    @Resource
	private WebServiceContext context;
    
    public WebServiceContext getContext() {
		return this.context;
	}
    
    public SonosService(Properties conf) {    	
    	AUTH_API_URI = conf.getProperty("AUTH_API_URI", AUTH_API_URI_DEFAULT);
    	GRAPH_API_URI = conf.getProperty("GRAPH_API_URI", GRAPH_API_URI_DEFAULT);
    	MUSIC_FOLDER = parseFolder(conf.getProperty("MUSIC_FOLDER", System.getenv("MUSIC_FOLDER")));
    	isDebug = Boolean.parseBoolean(conf.getProperty("SETDEBUG", "false"));
    	
    	GRAPH_CLIENT_ID = conf.getProperty("GRAPH_CLIENT_ID", System.getenv("GRAPH_CLIENT_ID"));

    	MIXPANEL_PROJECT_TOKEN = conf.getProperty("MIXPANEL_PROJECT_TOKEN", System.getenv("MIXPANEL_PROJECT_TOKEN"));
    	initializeMetrics();
    	
    	COM_ROOT_LOGGER.setLevel(java.util.logging.Level.OFF);
    	
    	logger.info("Initialized SonosService");
    }
    
    public SonosService () {
    	AUTH_API_URI = AUTH_API_URI_DEFAULT;
    	GRAPH_API_URI = GRAPH_API_URI_DEFAULT;
    	MUSIC_FOLDER = parseFolder(System.getenv("MUSIC_FOLDER"));
    	
    	MIXPANEL_PROJECT_TOKEN = System.getenv("MIXPANEL_PROJECT_TOKEN");
    	GRAPH_CLIENT_ID = System.getenv("GRAPH_CLIENT_ID");
    	initializeMetrics();
    	
    	COM_ROOT_LOGGER.setLevel(java.util.logging.Level.OFF);
    	
    	logger.info("Initialized SonosService");
    }   
    
    public void initializeMetrics() {
    	messageBuilder = new MessageBuilder(MIXPANEL_PROJECT_TOKEN);    	
    }
    
	@Override
	public String getScrollIndices(String id) throws CustomFault {
		logger.debug("getScrollIndices id:"+id);
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public AddToContainerResult addToContainer(String id, String parentId,
			int index, String updateId) throws CustomFault {
		logger.debug("addToContainer");
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public GetExtendedMetadataResponse getExtendedMetadata(
			GetExtendedMetadata parameters) throws CustomFault {
		logger.debug("getExtendedMetadata id:"+parameters.getId());

		GraphAuth auth = getGraphAuth();
		String id = parameters.getId();
		ExtendedMetadata metadata = new ExtendedMetadata();

		if("root".equals(id) || SonosService.FILES.equals(id) || ItemType.SEARCH.value().equals(id)) {
			// Not OneDrive items
			MediaCollection mc = new MediaCollection();
			mc.setId(id);
			mc.setItemType("root".equals(id) ? ItemType.COLLECTION : ItemType.SEARCH);
			mc.setTitle(!"root".equals(id) ? "Files" : hasMusicFolder() ? MUSIC_FOLDER.substring(MUSIC_FOLDER.lastIndexOf('/')+1) : "OneDrive");
			mc.setCanPlay(false);
			metadata.setMediaCollection(mc);
		} else {
			// Strip the folder:, file: or audio: prefix
			Item m = getItem(id.substring(id.indexOf(':')+1), auth);
			if(m.getType() == null) {
				throwSoapFault(ITEM_NOT_FOUND);
			} else if(isAudio(m)) {
				MediaMetadata mmd = buildMMD(m);
				mmd.setId(id);
				metadata.setMediaMetadata(mmd);
			} else {
				metadata.setMediaCollection(buildMC(m));
			}
		}

		GetExtendedMetadataResponse response = new GetExtendedMetadataResponse();
		response.setGetExtendedMetadataResult(metadata);
		return response;
	}

	@Override
	public ReportPlaySecondsResult reportPlaySeconds(String id, int seconds, String contextId, String privateData,
			Integer offsetMillis) throws CustomFault {
		logger.debug("reportPlaySeconds id:"+id+" seconds:"+seconds);
		
		return null;
	}

	@Override
	public void reportStatus(String id, int errorCode, String message)
			throws CustomFault {
		logger.debug("reportStatus");
		// TODO Auto-generated method stub		
	}

	@Override
	public RateItemResponse rateItem(RateItem parameters) throws CustomFault {
		logger.debug("rateItem id:"+parameters.getId()+" rating:"+parameters.getRating());

		
		return null;
	}

	@Override
	public void reportAccountAction(String type) throws CustomFault {
		logger.debug("reportAccountAction");
		// TODO Auto-generated method stub

	}

	@Override
	public GetExtendedMetadataTextResponse getExtendedMetadataText(
			GetExtendedMetadataText parameters) throws CustomFault {
		logger.debug("getExtendedMetadataText id:"+parameters.getId());
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public RenameContainerResult renameContainer(String id, String title)
			throws CustomFault {
		logger.debug("renameContainer");
		// TODO Auto-generated method stub
		
		return null;
	}

	@Override
	public void setPlayedSeconds(String id, int seconds, String contextId, String privateData, Integer offsetMillis)
			throws CustomFault {
		logger.debug("setPlayedSeconds id:"+id+" sec:"+seconds);		
	}

	@Override
	public LastUpdate getLastUpdate() throws CustomFault {
		logger.debug("getLastUpdate");
	
		GraphAuth auth = getGraphAuth();
		
		sentMetricsEvent(auth.getHouseholdId(), "getLastUpdate", null);
		
		String path = DRIVE_ROOT+"/delta";		
		String json = graphApiGetRequest(path, 1, null, auth);						
		
		LastUpdate response = new LastUpdate();        		
		JsonElement element = JsonParser.parseString(json);			        							
		JsonArray mainResultList = element.getAsJsonObject().getAsJsonArray("value");			
		String lastUpdate = null;
		
        if (mainResultList != null && mainResultList.size() > 0) {
        	lastUpdate = mainResultList.get(0).getAsJsonObject().get("lastModifiedDateTime").getAsString();
        }
        if(hasMusicFolder()) {
        	// Let Sonos reload its lists when another folder is configured
        	lastUpdate += " "+sha256(MUSIC_FOLDER).substring(0, 8);
        }
        logger.debug("Last modifed: "+lastUpdate);
		response.setCatalog(lastUpdate);	
		return response;
	}
	
	@Override
	public DeviceLinkCodeResult getDeviceLinkCode(String householdId)
			throws CustomFault {	
		logger.debug("getDeviceLinkCode");

		sentMetricsEvent(householdId, "getDeviceLinkCode", null);

		return requestDeviceLink(householdId);
	}

	private DeviceLinkCodeResult requestDeviceLink(String householdId) {
		Form form = new Form();
		form.param("client_id", GRAPH_CLIENT_ID);						
				
		if(isAppFolder()) {
			form.param("scope", "user.read "+ 
					"Files.ReadWrite.AppFolder "+
					"offline_access");
		} else {
			form.param("scope", "user.read "+ 
					"files.read "+
					"offline_access");
		}
				
		// https://docs.microsoft.com/en-us/azure/active-directory/develop/v2-oauth2-device-code		
		String json = "";
		Client client = ClientBuilder.newClient();
		try {
			json = client.target(AUTH_API_URI+"devicecode")
					.request(MediaType.APPLICATION_FORM_URLENCODED_TYPE)
					.post(Entity.entity(form,MediaType.APPLICATION_FORM_URLENCODED_TYPE), String.class);
		} catch (NotAuthorizedException e) {
			logger.info(householdId.hashCode() +": login NotAuthorized, sending LOGIN_INVALID");
			logger.debug(householdId.hashCode() +": "+e.getMessage());
			logger.error(readBody(e.getResponse()));
			throwSoapFault(LOGIN_INVALID);
		} catch (BadRequestException e) {
			logger.error("Bad request: "+e.getMessage());
			logger.error(readBody(e.getResponse()));
			throwSoapFault(SERVICE_UNKNOWN_ERROR);
		} finally {
			client.close();
		}
		
        JsonElement element = JsonParser.parseString(json);
        String verification_uri = "";
        String user_code = "";
        String device_code = "";
        if (element.isJsonObject()) {
        	JsonObject root = element.getAsJsonObject();
            verification_uri = root.has("verification_uri") ? root.get("verification_uri").getAsString() : null;
            user_code = root.has("user_code") ? root.get("user_code").getAsString() : null;
            device_code = root.has("device_code") ? root.get("device_code").getAsString() : null;
            logger.info(householdId.hashCode() +": Got verification uri");
        }
		    
        DeviceLinkCodeResult response = new DeviceLinkCodeResult();
		response.setLinkCode(user_code);
		response.setRegUrl(verification_uri);
		response.setLinkDeviceId(device_code);
        response.setShowLinkCode(true);
		return response;
	}

	@Override
	public void deleteItem(String favorite) throws CustomFault {
		logger.debug("deleteItem");
		// TODO Auto-generated method stub

	}

	@Override
	public DeviceAuthTokenResult getDeviceAuthToken(String householdId, String linkCode, String linkDeviceId,
			String callbackPath) throws CustomFault {
		logger.debug("getDeviceAuthToken");

		Form form = new Form();
		form.param("client_id", GRAPH_CLIENT_ID);						
		form.param("device_code", linkDeviceId);
		form.param("grant_type", "urn:ietf:params:oauth:grant-type:device_code");
		
		String json = "";
		Client client = ClientBuilder.newClient();
		try {
			json = client.target(AUTH_API_URI + "token")
					.request(MediaType.APPLICATION_FORM_URLENCODED_TYPE)
					.post(Entity.entity(form,MediaType.APPLICATION_FORM_URLENCODED_TYPE), String.class);
		} catch (NotAuthorizedException e) {
			logger.info(householdId.hashCode() +": Not linked retry");
			logger.debug(householdId.hashCode() +": "+e.getMessage());
			logger.debug(householdId.hashCode() +": Detailed response: "+readBody(e.getResponse()));
			throwSoapFault(NOT_LINKED_RETRY, "NOT_LINKED_RETRY", "5");
		} catch (BadRequestException e) {
			String body = readBody(e.getResponse());
			String error = getErrorCode(body);
			if("authorization_pending".equals(error) || "slow_down".equals(error)) {
				logger.info(householdId.hashCode() +": Not linked retry");
				throwSoapFault(NOT_LINKED_RETRY, "NOT_LINKED_RETRY", "5");
			}
			logger.error("Bad request: "+e.getMessage());
			logger.error(body);
			throwSoapFault(NOT_LINKED_FAILURE, "NOT_LINKED_FAILURE", "6");
		} finally {
			client.close();
		}

		JsonElement element = JsonParser.parseString(json);
        String access_token = null;
        String refresh_token = null;
        if (element.isJsonObject()) {
        	JsonObject root = element.getAsJsonObject();
        	access_token = root.has("access_token") ? root.get("access_token").getAsString() : null;
        	refresh_token = root.has("refresh_token") ? root.get("refresh_token").getAsString() : null;
            logger.info(householdId.hashCode() +": Got token");
        }
        if(access_token == null) {
        	logger.error(householdId.hashCode() +": Token response had no access_token");
        	throwSoapFault(NOT_LINKED_FAILURE, "NOT_LINKED_FAILURE", "6");
        }

        return buildAuthTokenResult(householdId, access_token, refresh_token);
	}

	private DeviceAuthTokenResult buildAuthTokenResult(String householdId, String access_token, String refresh_token) {
		UserInfo userInfo = requestUserInfo(householdId, access_token);

        if(access_token.length() > MAX_TOKEN_LENGTH) {
        	access_token = compressToken(access_token);
        }

		sentMetricsEvent(householdId, "getDeviceAuthToken", null);

        DeviceAuthTokenResult response = new DeviceAuthTokenResult();
		response.setAuthToken(packToken(access_token, refresh_token));
		response.setPrivateKey(refresh_token);
		response.setUserInfo(userInfo);
		return response;
	}

	/** Sonos stores this with the account. Signing in still works without it. */
	private static UserInfo requestUserInfo(String householdId, String access_token) {
		Client client = ClientBuilder.newClient();
		try {
			return buildUserInfo(client.target(GRAPH_API_URI)
					.path(USER_PROFILE)
					.request(MediaType.APPLICATION_JSON_TYPE)
					.header("Authorization", "Bearer " + access_token)
					.get(String.class));
		} catch (RuntimeException e) {
			logger.error(householdId.hashCode() +": Could not get user info: "+e.getClass().getSimpleName());
			return null;
		} finally {
			client.close();
		}
	}

	private static UserInfo buildUserInfo(String json) {
		UserInfo info = new UserInfo();
		// Sonos asks for a stable id that does not identify the user
		info.setUserIdHashCode(sha256(JsonParser.parseString(json).getAsJsonObject().get("id").getAsString()));
		return info;
	}

	@Override
	public CreateContainerResult createContainer(String containerType,
			String title, String parentId, String seedId) throws CustomFault {
		logger.debug("createContainer");
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ReorderContainerResult reorderContainer(String id, String from,
			int to, String updateId) throws CustomFault {
		logger.debug("reorderContainer");
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void getMediaURI(String id, MediaUriAction action, Integer secondsSinceExplicit,
			Holder<String> deviceSessionToken, Holder<String> getMediaURIResult,
			Holder<EncryptionContext> deviceSessionKey, Holder<EncryptionContext> contentKey,
			Holder<HttpHeaders> httpHeaders, Holder<Integer> uriTimeout,
			Holder<PositionInformation> positionInformation, Holder<String> privateDataFieldName) throws CustomFault {
		logger.debug("getMediaURI id:"+id);
		
		GraphAuth auth = getGraphAuth();	
				
		Item m = getItem(id.replaceAll(SonosService.AUDIO+":",""), auth);

		getMediaURIResult.value = m.getFileUri();	
	}

	@Override
	public GetMediaMetadataResponse getMediaMetadata(GetMediaMetadata parameters)
			throws CustomFault {
		logger.debug("getMediaMetadata id:"+parameters.getId());
		
		GraphAuth auth = getGraphAuth();	
		
		Item m = getItem(parameters.getId(), auth);
		
		GetMediaMetadataResponse response = new GetMediaMetadataResponse();		
		response.setGetMediaMetadataResult(buildMMD(m));					
		return response;
	}

	@Override
	public GetMetadataResponse getMetadata(GetMetadata parameters)
			throws CustomFault {
		logger.debug("getMetadata id:"+parameters.getId()+" count:"+parameters.getCount()+" index:"+parameters.getIndex());

		GraphAuth auth = getGraphAuth();		
        
        // Mixpanel event
//		if(parameters.getId().equals(SonosService.PROGRAM+":"+SonosService.DEFAULT)
//			|| parameters.getId().equals(ItemType.SEARCH.value())) {
//						
//		        JSONObject props = new JSONObject();
//		        try {
//					props.put("Program", parameters.getId());
//				} catch (JSONException e) {
//					// TODO Auto-generated catch block
//					e.printStackTrace();
//				}        
//		        
//		        sentMetricsEvent(auth.getHouseholdId(), "getMetadata", props);			        		      
//		}        
		
        GetMetadataResponse response = new GetMetadataResponse();
        MediaList ml = new MediaList();
        
		if(parameters.getId().equals("root")) {						
			if(hasMusicFolder()) {
				ml = getFolderItems(musicFolderPath(), musicFolderPath()+":/children", parameters, auth);
				if(ml.getMediaCollectionOrMediaMetadata().stream().anyMatch(m -> m instanceof MediaMetadata)) {
					// The Sonos app shows an empty page if there are songs on the first one
					Item folder = new Item(JsonParser.parseString(graphApiGetRequest(musicFolderPath(), 1, null, auth)).getAsJsonObject());
					ml = new MediaList();
					ml.getMediaCollectionOrMediaMetadata().add(buildMC(folder));
					ml.setCount(1);
					ml.setTotal(1);
				}
			} else {
				String folder = isAppFolder() ? DRIVE_APPFOLDER : DRIVE_ROOT;
				ml = getFolderItems(folder, folder+"/children", parameters, auth);
			}
		} else if(parameters.getId().startsWith(SonosService.FOLDER)) {
			String folderId = parameters.getId().replaceAll(SonosService.FOLDER+":","");
			if(hasMusicFolder()) {
				// Only to check that it is in the music folder
				getItem(folderId, auth);
			}
			ml = getFolderItems("/me/drive/items/"+folderId, "/me/drive/items/"+folderId+"/children", parameters, auth);
		} else if(parameters.getId().equals(ItemType.SEARCH.value())) {						
			List<AbstractMedia> mcList = ml.getMediaCollectionOrMediaMetadata();
			
			MediaCollection mc1 = new MediaCollection();			
			mc1.setTitle("Files");
			mc1.setId(SonosService.FILES);
			mc1.setItemType(ItemType.SEARCH);
			mc1.setCanPlay(false);
			mcList.add(mc1);			 					
			
			ml.setCount(mcList.size());
			ml.setTotal(mcList.size());
		} else {
			return null;
		}
		
		ml.setIndex(parameters.getIndex());
		response.setGetMetadataResult(ml);
				
		logger.info(auth.getHouseholdId().hashCode() + ": Got Metadata for "+parameters.getId()+", "+response.getGetMetadataResult().getCount()+" Index:"+ml.getIndex()+" Count:"+ml.getCount()+ " Total: "+ml.getTotal());
		return response;
	}	
	
	private static String parseFolder(String folder) {
		folder = folder == null ? "" : folder.trim().replaceAll("^/+|/+$", "");
		return folder.isEmpty() ? null : folder;
	}

	private boolean hasMusicFolder() {
		return MUSIC_FOLDER != null && !isAppFolder();
	}

	private static String musicFolderPath() {
		StringBuilder path = new StringBuilder(DRIVE_ROOT+":");
		for(String name : MUSIC_FOLDER.split("/+")) {
			path.append("/").append(URLEncoder.encode(name, StandardCharsets.UTF_8).replace("+", "%20"));
		}
		return path.toString();
	}

	/** Loads an item, but only if it is in the music folder. Sonos can still know others, e.g. from favorites. */
	private Item getItem(String id, GraphAuth auth) {
		JsonObject json = JsonParser.parseString(graphApiGetRequest("me/drive/items/"+id, 1, null, auth)).getAsJsonObject();
		if(hasMusicFolder() && !isInMusicFolder(json)) {
			logger.info(auth.getHouseholdId().hashCode() +": Item is not in the music folder");
			throwSoapFault(ITEM_NOT_FOUND);
		}
		return new Item(json);
	}

	private static boolean isInMusicFolder(JsonObject item) {
		JsonObject parent = item.getAsJsonObject("parentReference");
		// e.g. /drives/123/root:/Music/Kids
		String path = parent != null && parent.has("path") ? parent.get("path").getAsString() : "";
		int start = path.indexOf("root:");
		if(start < 0 || !item.has("name")) {
			logger.error("Item has no path");
			return false;
		}
		path = path.substring(start + "root:".length());
		try {
			path = URLDecoder.decode(path.replace("+", "%2B"), StandardCharsets.UTF_8);
		} catch (IllegalArgumentException e) {
			// Was not encoded, e.g. 100% Hits
		}
		path = path + "/" + item.get("name").getAsString() + "/";
		// OneDrive ignores case
		return path.toLowerCase(Locale.ROOT).startsWith("/"+MUSIC_FOLDER.replaceAll("/+", "/").toLowerCase(Locale.ROOT)+"/");
	}

	private MediaList getFolderItems(String folder, String path, GetMetadata parameters, GraphAuth auth) {
		int index = parameters.getIndex();
		String skipToken = null;

		if(index > 0) {
			skipToken = getSkipToken(path, index, auth);
			if(skipToken == null) {
				return pastEndMediaList(index);
			}
		}

		String json = graphApiGetRequest(path, Math.min(parameters.getCount(), MAX_PAGE_SIZE), skipToken, auth);
		JsonObject root = JsonParser.parseString(json).getAsJsonObject();
		boolean hasMore = root.has("@odata.nextLink");
		if(index == 0 && !hasMore) {
			return parseMediaListResponse(auth.getHouseholdId(), json, false);
		}

		// Sonos needs full pages and the same total on each of them. The list has no total for
		// OneDrive, so take it from the folder, and keep every item so that the indexes match.
		MediaList ml = parseMediaListResponse(auth.getHouseholdId(), json, true);
		int total;
		if(root.has("@odata.count")) {
			total = root.get("@odata.count").getAsInt();
		} else {
			total = new Item(JsonParser.parseString(graphApiGetRequest(folder, 1, null, auth)).getAsJsonObject()).getChildCount();
		}
		ml.setTotal(Math.max(total, index + ml.getCount() + (hasMore ? 1 : 0)));
		return ml;
	}

	/** Returns the token for the page starting at index, or null if the list ends before that. */
	private String getSkipToken(String path, int index, GraphAuth auth) {
		String skipToken = null;
		int remaining = index;
		// Large pages can be split up by OneDrive
		while(remaining > 0) {
			JsonObject root = JsonParser.parseString(graphApiGetRequest(path, remaining, skipToken, auth)).getAsJsonObject();
			JsonArray values = root.getAsJsonArray("value");
			int numResults = values != null ? values.size() : 0;
			logger.debug(String.format("Skipping %d of %d results", numResults, remaining));
			// No nextLink means the requested index is at or past the end of the list
			if(numResults == 0 || !root.has("@odata.nextLink")) {
				return null;
			}
			Matcher matcher = SKIP_TOKEN.matcher(root.get("@odata.nextLink").getAsString());
			if(!matcher.find()) {
				logger.error("No skiptoken in nextLink");
				return null;
			}
			skipToken = matcher.group(1);
			remaining -= numResults;
		}
		return skipToken;
	}

	private static MediaList pastEndMediaList(int index) {
		MediaList ml = new MediaList();
		ml.setCount(0);
		ml.setTotal(index);
		return ml;
	}

	private static String readBody(Response r) {
		try (Response response = r) {
			return response.readEntity(String.class);
		} catch (RuntimeException e) {
			return "";
		}
	}

	private static String getErrorCode(String body) {
		try {
			JsonElement element = JsonParser.parseString(body);
			if(element.isJsonObject() && element.getAsJsonObject().has("error")) {
				JsonElement error = element.getAsJsonObject().get("error");
				return error.isJsonPrimitive() ? error.getAsString() : null;
			}
		} catch (RuntimeException e) {
			// Not JSON
		}
		return null;
	}

	private static boolean isAudio(Item m) {
		return m.getType() == Item.FileType.audio
				|| (m.getType() == Item.FileType.file
					&& ((m.getName() != null && m.getName().endsWith(".flac"))
						|| (m.getMimeType() != null && m.getMimeType().contains("audio"))));
	}
	
	private String graphApiGetRequest(String path, int count, String skipToken, GraphAuth auth) {
		String json = "";
		Client client = ClientBuilder.newClient();
		try {
			WebTarget target = client
					.target(GRAPH_API_URI)
					.path(path);
					//.queryParam("filter", "audio ne null or folder ne null");
			if(!path.endsWith("/delta") && !path.equals(USER_PROFILE)) {
				target = target.queryParam("expand", "thumbnails");
			}
			if(count > 1 || path.endsWith("/children") || path.contains("/search(")) {
				target = target.queryParam("top", count);
			}
			if(skipToken != null) {
				target = target.queryParam("$skipToken", skipToken);
			}
			if(count > 100 && count != Integer.MAX_VALUE) {
				target = target.queryParam("select", "id");
			}		
			json = target.request(MediaType.APPLICATION_JSON_TYPE)
				  .header("Authorization", "Bearer " + auth.getDeviceCode())
				  .get(String.class);
		} catch (NotAuthorizedException e) {
			logger.debug("request NotAuthorized: "+e.getMessage()+", trying to refresh token");
			logger.error(readBody(e.getResponse()));
			GraphAuth newAuth = refreshToken();
			throwSoapFault(TOKEN_REFRESH_REQUIRED, newAuth);
		} catch (BadRequestException e) {
			logger.error("Bad request: "+e.getMessage());
			String body = readBody(e.getResponse());
			logger.error(body);
			if("invalid_grant".equals(getErrorCode(body))) {
				logger.info("Throwing expired token during API refresh");
				throwSoapFault(AUTH_TOKEN_EXPIRED);
			}
			throwSoapFault(SERVICE_UNKNOWN_ERROR);
		} catch (NotFoundException e) {
			logger.error("Not found: "+e.getMessage());
			readBody(e.getResponse());
			throwSoapFault(ITEM_NOT_FOUND);
		} catch (WebApplicationException e) {
			logger.error("Graph API error: "+e.getMessage());
			readBody(e.getResponse());
			throwSoapFault(SERVICE_UNAVAILABLE);
		} finally {
			client.close();
		}
		return json;
	}
	
	private static MediaList parseMediaListResponse(String userId, String json, boolean keepUnknown) {
		JsonElement element = JsonParser.parseString(json);		
	        
		JsonArray mainResultList = element.getAsJsonObject().getAsJsonArray("value");			
		
        if (mainResultList != null) { 
        	MediaList ml = new MediaList();
        	List<AbstractMedia> mcList = ml.getMediaCollectionOrMediaMetadata();    
        	
            for (int i = 0; i < mainResultList.size(); i++) { 
            	Item m = new Item(mainResultList.get(i).getAsJsonObject());
            	if(m.getType()==null && !keepUnknown) { 
            		logger.debug("Ignoring item with null type (e.g. .url files): "+m.getName());
            	} else if(isAudio(m)) {
            		mcList.add(buildMMD(m));
            	} else if(m.getType() == null
            			|| m.getType() == Item.FileType.folder
            			|| m.getType() == Item.FileType.file) {
            		mcList.add(buildMC(m));            			
            	}
			}
			ml.setCount(mcList.size());
			if(element.getAsJsonObject().has("@odata.count")) {
				ml.setTotal(element.getAsJsonObject().get("@odata.count").getAsInt());
				if(ml.getTotal()<100 && ml.getTotal()>mcList.size()) {
					ml.setTotal(ml.getTotal()-1);
				}
			} else {
				ml.setTotal(mcList.size());
			}							
        	logger.debug("Got program list: "+mcList.size());
        	return ml;
        } else {
        	return new MediaList();
        }
	}
	
	private static MediaCollection buildMC(Item m) {	
		MediaCollection mc = new MediaCollection();
				
		if(isAudio(m)) {
			mc.setId(SonosService.AUDIO+":"+m.getId());
			mc.setItemType(ItemType.TRACK);
			if(m.getTitle() != null && !m.getTitle().isEmpty()) {
				mc.setTitle(m.getTitle());
			} else {
				mc.setTitle(m.getName());
			}
			if(m.getArtist() != null) {
				mc.setArtist(m.getArtist());
			}
			if(m.getThumbnail() != null) {
				AlbumArtUrl art = new AlbumArtUrl();
				art.setValue(m.getThumbnail());
				mc.setAlbumArtURI(art);
			}
			mc.setCanPlay(true);
			mc.setCanEnumerate(false);
			
		} else if(m.getType() == null || m.getType().equals(Item.FileType.file)) {
			mc.setId(SonosService.FILE+":"+m.getId());
			mc.setItemType(ItemType.OTHER);
			mc.setTitle(m.getName());
			
			mc.setCanPlay(false);
			mc.setCanEnumerate(false);
		} else if(m.getType().equals(Item.FileType.folder)) {
			mc.setId(SonosService.FOLDER+":"+m.getId());
			mc.setItemType(ItemType.COLLECTION);
			mc.setTitle(m.getName());
			if(m.getChildCount() < CAN_PLAY_COUNT) {
				mc.setCanPlay(true);
			} else {
				mc.setCanPlay(false);
			}			
			mc.setCanEnumerate(true);	
		}
			
		return mc;
	}

	private static MediaMetadata buildMMD(Item m) {
		MediaMetadata mmd = new MediaMetadata();
		TrackMetadata tmd = new TrackMetadata();
		if(m==null)
			return null;
		
		mmd.setId(m.getId());
		if(m.getType() == Item.FileType.file && m.getName() != null && m.getName().endsWith(".flac")) {
			mmd.setMimeType("audio/flac");
		} else if (m.getMimeType() != null && m.getMimeType().endsWith("wma")) {
			mmd.setMimeType("audio/wma");
		}
		else {
			mmd.setMimeType(m.getMimeType());	
		}
		mmd.setItemType(ItemType.TRACK);
		mmd.setDisplayType("audio");

		if(m.getTitle() != null && !m.getTitle().isEmpty()) {
			mmd.setTitle(m.getTitle());
		} else {
			mmd.setTitle(m.getName());
		}
		
		if(m.getArtist() != null) {
			tmd.setArtist(m.getArtist());
		}								
		if(m.getAlbum() != null) {
			tmd.setAlbum(m.getAlbum());
		}
		
		if (m.getDuration() > 0) {
			tmd.setDuration(m.getDuration());
		}
		if(m.getThumbnail() != null) {
			AlbumArtUrl art = new AlbumArtUrl();
			art.setValue(m.getThumbnail());
			tmd.setAlbumArtURI(art);
		}
		tmd.setTrackNumber(m.getTrack());
		
		mmd.setTrackMetadata(tmd);		
		return mmd;
	}	
	
	@Override
	public GetSessionIdResponse getSessionId(GetSessionId parameters)
			throws CustomFault {
		logger.error("getSessionId (deprecated)");
		
		return null;
	}

	@Override
	public ContentKey getContentKey(String id, String uri, String deviceSessionToken) throws CustomFault {
		logger.debug("getContentKey");
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public RemoveFromContainerResult removeFromContainer(String id,
			String indices, String updateId) throws CustomFault {
		logger.debug("removeFromContainer");
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public DeleteContainerResult deleteContainer(String id) throws CustomFault {
		logger.debug("deleteContainer");
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void reportPlayStatus(String id, String status, String contextId, Integer offsetMillis) throws CustomFault {		
		logger.debug("reportPlayStatus");
		
	}

	@Override
	public String createItem(String favorite) throws CustomFault {
		logger.debug("createItem favorite:"+favorite);
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public SearchResponse search(Search parameters) throws CustomFault {
		logger.debug("search");
		
		GraphAuth auth = getGraphAuth();
		
		String path = String.format("%s/search(q='%s')", hasMusicFolder() ? musicFolderPath()+":" : DRIVE_ROOT, parameters.getTerm());
		String skipToken = null;

		if(parameters.getIndex() > 0) {
			skipToken = getSkipToken(path, parameters.getIndex(), auth);
		}

		SearchResponse response = new SearchResponse();
        MediaList ml;
		if(parameters.getIndex() > 0 && skipToken == null) {
			ml = pastEndMediaList(parameters.getIndex());
		} else {
			String json = graphApiGetRequest(path, parameters.getCount(), skipToken, auth);
			ml = parseMediaListResponse(auth.getHouseholdId(), json, false);
		}
		// Remove 1 since personal vault is not included in response
		ml.setTotal(ml.getTotal());
		ml.setIndex(parameters.getIndex());
		response.setSearchResult(ml);	
		return response;
	}

	@Override
	public AppLinkResult getAppLink(String householdId, String hardware, String osVersion, String sonosAppName,
			String callbackPath) throws CustomFault {
		logger.debug("getAppLink");

		sentMetricsEvent(householdId, "getAppLink", null);

		// Browser sign-in via Microsoft's device code page: the Sonos app opens regUrl and
		// shows the code, getDeviceAuthToken then polls for the token with linkDeviceId
		DeviceLinkCodeResult deviceLink = requestDeviceLink(householdId);

		AppLinkInfo info = new AppLinkInfo();
		info.setAppUrlStringId("SIGN_IN");
		info.setDeviceLink(deviceLink);

		AppLinkResult result = new AppLinkResult();
		result.setAuthorizeAccount(info);
		return result;
	}
	
	@Override
	public UserInfo getUserInfo() throws CustomFault {
		logger.debug("getUserInfo");

		return buildUserInfo(graphApiGetRequest(USER_PROFILE, 1, null, getGraphAuth()));
	}

	private static String sha256(String value) {
		try {
			byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
			return String.format("%064x", new BigInteger(1, hash));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
	
	@Override
	public DeviceAuthTokenResult refreshAuthToken() throws CustomFault {
		logger.debug("refreshAuthToken");

		// Called by Sonos when a REST request returned 401, the credentials header has the expired token
		GraphAuth newAuth = refreshToken();

		DeviceAuthTokenResult response = new DeviceAuthTokenResult();
		response.setAuthToken(newAuth.getDeviceCode());
		response.setPrivateKey(newAuth.getRefreshToken());
		return response;
	}
	
	/////////////////////////////////////////////////////////////////////////////////////////////////////////////
	// Private methods
	/////////////////////////////////////////////////////////////////////////////////////////////////////////////	
	
	/**
	 * The Sonos app does not send the private key with its requests, only the auth token.
	 * Keep the refresh token in there as well, so that an expired token can be renewed.
	 */
	private static String packToken(String access_token, String refresh_token) {
		if(refresh_token == null) {
			return access_token;
		}
		String packed = access_token + REFRESH_TOKEN_SEPARATOR + refresh_token;
		if(packed.length() > MAX_TOKEN_LENGTH) {
			logger.warn("No room for the refresh token in the auth token: "+packed.length());
			return access_token;
		}
		return packed;
	}

	private String compressToken(String token) {
		logger.info("Access token too long, compressing...");
		String compressed_token = null;
		String[] tokenParts = token.split("\\.");			
		if(tokenParts.length==3) {						
			// JWT segments are base64url encoded
			byte[] decodedFirstTokenPart = Base64.getUrlDecoder().decode(tokenParts[0]);
			byte[] decodedSecondTokenPart = Base64.getUrlDecoder().decode(tokenParts[1]);
			compressed_token = String.format("%s###%s###%s", new String(decodedFirstTokenPart, StandardCharsets.UTF_8), new String(decodedSecondTokenPart, StandardCharsets.UTF_8), tokenParts[2]);
			if (compressed_token.length() > 2048) {
				logger.error("Compressed token too long");
			}
		} else {
			throwSoapFault(NOT_LINKED_FAILURE);		
		}
		return compressed_token;
	}
	
	private void sentMetricsEvent(String userId, String eventName, JSONObject properties) {
		properties = new JSONObject("{"
				+ "          \"properties\": {"
				+ "               \"environment\": \"gcp\""
				+ "          }"
				+ "     }");
		
		JSONObject sentEvent = messageBuilder.event(userId, eventName, properties);
	    
        ClientDelivery delivery = new ClientDelivery();
        delivery.addMessage(sentEvent);
        
        MixpanelAPI mixpanel = new MixpanelAPI();
        try {
			mixpanel.deliver(delivery);
		} catch (IOException e1) {
			logger.debug("Mixpanel error: "+eventName);
		}
	}
	
	private GraphAuth getGraphAuth() {
		Credentials creds = getCredentialsFromHeaders();
		if(creds == null || creds.getLoginToken() == null || creds.getLoginToken().getToken() == null)
			throwSoapFault(SESSION_INVALID);
		
		logger.debug("Got userId from header:"+creds.getLoginToken().getHouseholdId());		
		String token = creds.getLoginToken().getToken();
		String refresh_token = creds.getLoginToken().getKey();
		int separator = token.lastIndexOf(REFRESH_TOKEN_SEPARATOR);
		if(separator >= 0) {
			if(refresh_token == null || refresh_token.isEmpty()) {
				refresh_token = token.substring(separator + REFRESH_TOKEN_SEPARATOR.length());
			}
			token = token.substring(0, separator);
		}

		String access_token = null;
		if(token.startsWith("{") && token.contains("###")) {
		
			String[] tokenParts = token.split("###");
			if(tokenParts.length==3) {						
				Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
				String encodedFirstTokenPart = encoder.encodeToString(tokenParts[0].getBytes(StandardCharsets.UTF_8));
				String encodedSecondTokenPart = encoder.encodeToString(tokenParts[1].getBytes(StandardCharsets.UTF_8));
				access_token = String.format("%s.%s.%s", encodedFirstTokenPart, encodedSecondTokenPart, tokenParts[2]);
			} else {
				throwSoapFault(NOT_LINKED_FAILURE);		
			}
		} else {
			access_token = token;
		}
		
		return new GraphAuth(creds.getLoginToken().getHouseholdId(), access_token, refresh_token);
	}
	
	private GraphAuth refreshToken() {
		GraphAuth auth = getGraphAuth();		
		if(auth.getRefreshToken() == null || auth.getRefreshToken().isEmpty()) {
			logger.info(auth.getHouseholdId().hashCode() +": No refresh token, user has to sign in again");
			throwSoapFault(AUTH_TOKEN_EXPIRED);
		}
		
		Form form = new Form();
		form.param("client_id", GRAPH_CLIENT_ID);						
		form.param("refresh_token", auth.getRefreshToken());
		form.param("grant_type", "refresh_token");		
		
		if(isAppFolder()) {
			form.param("scope", "user.read "+ 
					"Files.ReadWrite.AppFolder "+
					"offline_access");
		} else {
			form.param("scope", "user.read "+ 
					"files.read "+
					"offline_access");
		}
		
		String json = "";
		Client client = ClientBuilder.newClient();
		try {
			json = client.target(AUTH_API_URI + "token")
					.request(MediaType.APPLICATION_FORM_URLENCODED_TYPE)
					.post(Entity.entity(form,MediaType.APPLICATION_FORM_URLENCODED_TYPE), String.class);
		} catch (NotAuthorizedException e) {
			logger.info(auth.getHouseholdId().hashCode() +": Not linked retry");
			logger.debug(auth.getHouseholdId().hashCode() +": "+e.getMessage());
			logger.debug(auth.getHouseholdId().hashCode() +": Detailed response: "+readBody(e.getResponse()));
			throwSoapFault(AUTH_TOKEN_EXPIRED);
		} catch (BadRequestException e) {
			logger.error("Bad request: "+e.getMessage());
			String body = readBody(e.getResponse());
			logger.debug(auth.getHouseholdId().hashCode() +": Detailed response: "+body);
			if("invalid_grant".equals(getErrorCode(body))) {
				logger.info("Throwing expired token during refresh");
				throwSoapFault(AUTH_TOKEN_EXPIRED);
			}
			throwSoapFault(SERVICE_UNKNOWN_ERROR);
		} finally {
			client.close();
		}
				
        JsonElement element = JsonParser.parseString(json);
        GraphAuth newAuth = new GraphAuth(); 
        if (element.isJsonObject()) {
        	JsonObject root = element.getAsJsonObject();
        	
        	String access_token = root.get("access_token").getAsString();
        	// Sonos needs the refresh token back even if it did not change
        	String refresh_token = root.has("refresh_token") ? root.get("refresh_token").getAsString() : auth.getRefreshToken();
        	
        	if(access_token.length() > MAX_TOKEN_LENGTH) {	
        		access_token = compressToken(access_token);
        		logger.info("Token compressed from "+access_token.length());
            }
        	        	        
        	newAuth.setDeviceCode(packToken(access_token, refresh_token));
        	newAuth.setRefreshToken(refresh_token);
            logger.info(auth.getHouseholdId().hashCode() +": Got refreshed token "+access_token.length()+" "+refresh_token.length());
        }
		           
        return newAuth;
	}
	
	private boolean isAppFolder() {
		if(this.context != null) {
			return this.context.getMessageContext().get("org.apache.cxf.request.url").toString().contains("soap_appfolder");		
		} else {
			return false;
		}		
	}
	
	private static void throwSoapFault(String faultMessage) {
		throwSoapFault(faultMessage, "", "", null);
	}
	
	private static void throwSoapFault(String faultMessage, GraphAuth newAuth) {
		throwSoapFault(faultMessage, "", "", newAuth);
	}
	
	private static void throwSoapFault(String faultMessage, String ExceptionDetail, String SonosError) {
		throwSoapFault(faultMessage, ExceptionDetail, SonosError, null);
	}
	
	private static void throwSoapFault(String faultMessage, String ExceptionDetail, String SonosError, GraphAuth newAuth) throws RuntimeException {
		SOAPFault soapFault;
		try {
            soapFault = SOAPFactory.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL).createFault();
            soapFault.setFaultString(faultMessage);
            soapFault.setFaultCode(new QName(faultMessage));
            
            if(!ExceptionDetail.isEmpty() && !SonosError.isEmpty()) {            
            	Detail detail = soapFault.addDetail();
            	SOAPElement el1 = detail.addChildElement("ExceptionInfo");
    	        el1.setValue(ExceptionDetail);
	            SOAPElement el = detail.addChildElement("SonosError");
	            el.setValue(SonosError);	            
            }
            if(newAuth != null) {
            	Detail detail = soapFault.addDetail();
            	SOAPElement container = detail.addChildElement("refreshAuthTokenResult", "ns", SONOS_NAMESPACE);
            	SOAPElement el1 = container.addChildElement("authToken", "ns", SONOS_NAMESPACE);
            	el1.setValue(newAuth.getDeviceCode());
            	SOAPElement el2 = container.addChildElement("privateKey", "ns", SONOS_NAMESPACE);
            	el2.setValue(newAuth.getRefreshToken());
            }
            
        } catch (Exception e2) {
            throw new RuntimeException("Problem processing SOAP Fault on service-side." + e2.getMessage());
        }
            throw new SOAPFaultException(soapFault);

    }		
	
	private Credentials getCredentialsFromHeaders() {
		if(isDebug) {
			Credentials c = new Credentials();
			LoginToken t = new LoginToken();
			t.setHouseholdId("[thehouseholdid]");
			t.setToken("[thetoken]");
			t.setKey("[thekey]");
			c.setLoginToken(t);
			return c;
		}
		if(context == null)
			return null;
		MessageContext messageContext = context.getMessageContext();
		if (messageContext == null
				|| !(messageContext instanceof WrappedMessageContext)) {
			logger.error("Message context is null or not an instance of WrappedMessageContext.");
			return null;
		}

		Message message = ((WrappedMessageContext) messageContext)
				.getWrappedMessage();
		List<Header> headers = CastUtils.cast((List<?>) message
				.get(Header.HEADER_LIST));
		if (headers != null) {
			for (Header h : headers) {
				Object o = h.getObject();
				// Unwrap the node using JAXB
				if (o instanceof Node) {
					JAXBContext jaxbContext;
					try {
						jaxbContext = new JAXBDataBinding(Credentials.class)
								.getContext();
						Unmarshaller unmarshaller = jaxbContext
								.createUnmarshaller();
						o = unmarshaller.unmarshal((Node) o);
					} catch (JAXBException e) {
						// failed to get the credentials object from the headers
						logger.error(
								"JaxB error trying to unwrapp credentials", e);
					}
				}
				if (o instanceof Credentials) {
					return (Credentials) o;										
				} else {
					logger.error("no Credentials object");
				}
			}
		} else {
			logger.error("no headers found");
		}
		return null;
	}
}
