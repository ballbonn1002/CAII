package com.cubesofttech.action;

import okhttp3.*;

import com.cubesofttech.dao.UserDAO;
import com.cubesofttech.model.User;
import com.cubesofttech.service.LoginService;
import com.cubesofttech.service.FileAttachmentService;
import com.cubesofttech.system.Constant;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.opensymphony.xwork2.ActionSupport;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.springframework.beans.factory.annotation.Autowired;

public class LineLoginAction extends ActionSupport {

	private static final Logger log = Logger.getLogger(LineLoginAction.class);
	HttpServletRequest request = ServletActionContext.getRequest();
	
    // data from LINE Developer Console
    private static final String CHANNEL_ID = Constant.getLineChannel_id();;
    private static final String CHANNEL_SECRET = Constant.getLineChannel_secret();
    private static final String CALLBACK_URL = Constant.getLineCallback_url();
    
    @Autowired
	private Constant constant;
    
    @Autowired
	private FileAttachmentService fileAttachmentService;
    
    @Autowired
	private UserDAO userDAO;

    @Autowired
	private LoginService loginService;
    
    private String authUrl;
    
    public String getAuthUrl() {
		return authUrl;
	}

	public void setAuthUrl(String authUrl) {
		this.authUrl = authUrl;
	}

    /**
     * 1. Method create URL and link to LINE Login page
     */
    public String login() {
        // create State for protect CSRF
        String state = UUID.randomUUID().toString();
        ServletActionContext.getRequest().getSession().setAttribute("line_state", state);
        // add liff binding
        String platform = ServletActionContext.getRequest().getParameter("pf");
        ServletActionContext.getRequest().getSession().setAttribute("platform", "l".equals(platform) ? platform : null);

        authUrl = "https://access.line.me/oauth2/v2.1/authorize"
                + "?response_type=code"
                + "&client_id=" + CHANNEL_ID
                + "&redirect_uri=" + CALLBACK_URL
                + "&state=" + state
                // + "&scope=profile%20openid"; // get user profile
                + "&scope=profile%20openid" // get user profile
                + ("l".equals(platform) ? "&platform=" + platform : ""); // add liff binding
                
        return "redirect";
    }

	/**
     * 2. Method for get Callback from LINE
     */
    public String callback() {
    	log.debug("Line Login success!!");
        String code = request.getParameter("code");
        String state = request.getParameter("state");
        String sessionState = (String) request.getSession().getAttribute("line_state");
        User onlineUser = (User) request.getSession().getAttribute("onlineUser");
        // add liff binding
        String platform = (String) request.getSession().getAttribute("platform");
        request.getSession().removeAttribute("platform");

        // Check status State (protect CSRF)
        if (state == null || !state.equals(sessionState)) {
            addActionError("Invalid State.");
            // add liff binding
            if ("l".equals(platform)) {
                return "liff_error";
            }
            return ERROR;
        }

        //TODO:
        if (code != null) {
            try {
                String accessToken = getAccessToken(code);

                String lineId = getUserProfile(accessToken);
                
                log.debug(lineId);

                // check binding LINE User ID
                List<Map<String, Object>> userList = userDAO.findByLineId(lineId);
                
                // - if not: save and bind account
                if(userList == null || userList.isEmpty()) {
                	User user = userDAO.findById(onlineUser.getId());
                	user.setLine_id(lineId);
                	userDAO.update(user);
                } else {
                	String webLinelogin = constant.getWebLinelogin();
        			request.setAttribute("webLinelogin", webLinelogin);
            		addActionError("This account is bound, Please unbound last account before binding new account.");
                    // add liff binding
                    if ("l".equals(platform)) {
                        return "liff_error_callback";
                    }
                    return "error_callback";
                }

                // add liff binding
                if ("l".equals(platform)) {
                    return "liff_success";
                }

                return SUCCESS;
            } catch (Exception e) {
                addActionError("Failed to authenticate with LINE.");
                e.printStackTrace();
                // add liff binding
                if ("l".equals(platform)) {
                    return "liff_error";
                }
                return ERROR;
            }
        }
        
        // add liff binding
        if ("l".equals(platform)) {
            return "liff_error";
        }
        return ERROR;
    }

    private String getAccessToken(String code) throws Exception {
    	OkHttpClient client = new OkHttpClient();

        RequestBody formBody = new FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("redirect_uri", CALLBACK_URL)
                .add("client_id", CHANNEL_ID)
                .add("client_secret", CHANNEL_SECRET)
                .build();

        Request request = new Request.Builder()
                .url("https://api.line.me/oauth2/v2.1/token")
                .post(formBody)
                .build();

        try {
            Response response = client.newCall(request).execute();
            
            try (ResponseBody responseBody = response.body()) {
                String jsonResponse = responseBody.string();
                
                if (!response.isSuccessful()) {
                    throw new Exception("LINE API Error: " + jsonResponse);
                }

                JsonObject jsonObject = new JsonParser().parse(jsonResponse).getAsJsonObject();
                return jsonObject.get("access_token").getAsString();
            } // responseBody auto close protect Memory Leak
            
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    private String getUserProfile(String accessToken) throws Exception {
    	String profileUrl = "https://api.line.me/v2/profile";
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(profileUrl)
                .header("Authorization", "Bearer " + accessToken)
                .get()
                .build();

        try {
            Response response = client.newCall(request).execute();
            
            try (ResponseBody responseBody = response.body()) {
                String jsonResponse = responseBody.string();
                
                if (!response.isSuccessful()) {
                    throw new Exception("LINE Profile API Error: " + jsonResponse);
                }

                JsonObject jsonObject = new JsonParser().parse(jsonResponse).getAsJsonObject();
                
                String userId = jsonObject.get("userId").getAsString();
                String displayName = jsonObject.get("displayName").getAsString();
                
                //String pictureUrl = jsonObject.has("pictureUrl") ? jsonObject.get("pictureUrl").getAsString() : "";

                log.debug("LINE User ID: " + userId);
                log.debug("LINE Name: " + displayName);
                
                return userId; 
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
    
    public String unbound() {
        // add liff binding
        String platform = request.getParameter("pf");
    	try {
            String id = request.getParameter("id");
            log.debug(id);
            
            User user = userDAO.findById(id);
            
            if(user.getLine_id() != null) {
            	user.setLine_id(null);
                user.setUid_line_oa(null);
                userDAO.update(user);
            } else {
            	String webLinelogin = constant.getWebLinelogin();
    			request.setAttribute("webLinelogin", webLinelogin);
            	addActionError("No account binding, Please bind account.");
                // add liff binding
                if ("l".equals(platform)) {
                    return "liff_error_unbound";
                }
                return "error_unbound";
            }
            

            // add liff binding
            if ("l".equals(platform)) {
                return "liff_success";
            }
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            // add liff binding
            if ("l".equals(platform)) {
                return "liff_error";
            }
            return ERROR;
        }
    }
    
    public String liffLogin() {
    	try {
            String lineId = request.getParameter("lineUserId");
            String typeAction = request.getParameter("typeAction");
            log.debug(lineId);
            log.debug(typeAction);
            HttpSession session = request.getSession();
            User user = userDAO.findByLine(lineId);
            
            if(user != null) {
            	String imgPath = null;
            	if (user.getPath() != null) {
				    imgPath = fileAttachmentService.getFileUrl(user.getPath());
				}
            	
    			session.setAttribute("userImgPath", imgPath);
                session.setAttribute("user", user);
    			session.setAttribute("onlineUser", user);
    			// role ที่มีสิทธิ์ session.timeout.extended ได้ session timeout นานกว่าปกติ (ส่ง null ให้ query เอง)
    			loginService.applySessionTimeout(session, user, null);

    			switch (typeAction) {
    		    case "1":
    		    	return "returnCheck";
    		    case "2":
    		    	return "returnCheckList";
    		    case "3":
    		    	return "returnLeave";
    		    default:
    		    	return ERROR;
    			}
            } else {
            	return ERROR;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ERROR;
        }
    }
}