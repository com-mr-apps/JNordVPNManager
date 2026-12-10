/* Copyright (C) 2024 com.mr.apps - All Rights Reserved
 * You may use, distribute and modify this code under the
 * terms of the “Commons Clause” License Condition v1.0 and the
 * Common Development and Distribution License 1.0.
 *
 * You should have received a copy of the “Commons Clause” license with
 * this file. If not, please visit: https://github.com/com-mr-apps/JNordVpnManager
 */
package com.mr.apps.JNordVpnManager.utils;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.mr.apps.JNordVpnManager.Starter;
import com.mr.apps.JNordVpnManager.commandInterfaces.base.CallCommand;
import com.mr.apps.JNordVpnManager.commandInterfaces.base.Command;
import com.mr.apps.JNordVpnManager.geotools.UtilMapGeneration;
import com.mr.apps.JNordVpnManager.gui.settings.JUserPrefsDialog;
import com.mr.apps.JNordVpnManager.nordvpn.NvpnGroups.NordVPNEnumGroups;
import com.mr.apps.JNordVpnManager.utils.String.StringFormat;
import com.mr.apps.JNordVpnManager.gui.GuiMenuBar;
import com.mr.apps.JNordVpnManager.gui.connectLine.GuiCommandsToolBar;
import com.mr.apps.JNordVpnManager.gui.connectLine.GuiConnectLine;
import com.mr.apps.JNordVpnManager.gui.settings.JSettingsPanelField;

/**
 * Class to manage the application User Preferences.<p>
 * storage location (Linux): ~/.java/.userPrefs<br>
 * It also defines/manages the settings (preferences) panel
 */
public class UtilPrefs
{
   public static final String  PREFRENCES_ADDON_NODE                    = "com/mr/apps/JNordVpnManager/Settings/AddOns";
   
   public static final String  PREFERENCES_GENERAL                      = "General";
   public static final String  PREFERENCES_DEBUG                        = "Debug";
   public static final String  PREFERENCES_SE                           = "SE";

   private static final String ACCOUNTREMINDER                          = "ACCOUNTREMINDER";
   private static final String AUTOCONNECTMODE                          = "AUTOCONNECTMODE";
   private static final String AUTODISCONNECTMODE                       = "AUTODISCONNECTMODE";
   private static final String COMMAND_TIMEOUT                          = "COMMAND_TIMEOUT";
   private static final String CONSOLE_ACTIVE                           = "CONSOLE_ACTIVE";
   private static final String LOGFILE_ACTIVE                           = "LOGFILE_ACTIVE";
   private static final String LOGFILE_NAME                             = "LOGFILE_NAME";
   private static final String LOGFILE_TRACEINIT                        = "TRACEINIT";
   private static final String LOGFILE_TRACECMD                         = "TRACECMD";
   private static final String LOGFILE_TRACEDEBUG                       = "TRACEDEBUG";
   private static final String MESSAGE_AUTOCLOSE                        = "MESSAGEDIALOG_AUTOCLOSE";
   private static final String RECENTSERVER_LIST_LENGTH                 = "RECENTSERVER_LIST_LENGTH";
   private static final String RECENTSERVER_LIST                        = "RECENTSERVER_LIST";
   private static final String RECENTSERVER_COUNTRY                     = "RECENTSERVER_COUNTRY";
   private static final String RECENTSERVER_CITY                        = "RECENTSERVER_CITY";
   private static final String SERVERLIST_TIMESTAMP                     = "SERVERLIST_TIMESTAMP";
   private static final String SERVERLIST_DATA                          = "SERVERLIST_DATA";
   private static final String SERVERLIST_AUTOUPDATE                    = "SERVERLIST_AUTOUPDATE";
   private static final String URLCONNECTION_TIMEOUT                    = "URLCONNECTION_TIMEOUT";
   private static final String ADDON_PATH                               = "ADDON_PATH";
   private static final String WORLDMAP_IMAGE                           = "WORLDMAP_IMAGE";
   private static final String WORLDMAP_IMAGE_DISPLAY_MODE              = "WORLDMAP_IMAGE_DISPLAY_MODE";

   // internal used current states (exported/imported)
   private static final String TIMER_DEFAULT_VALUE                      = "TIMER_DEFAULT_VALUE";
   private static final String COMMANDS_TOOLBAR                         = "COMMANDS_TOOLBAR";
   private static final String ALLOWLIST_DEACTIVATED                    = "ALLOWLIST_DEACTIVATED";

   // Supporter Edition
   private static final String SE_UI_THEME                              = "SE_UI_THEME";

   // internal used current states (not exported/imported)
   // private static final String COMPACTMODE = "COMPACTMODE";
   // private static final String RECENTSERVER_REGION = "RECENTSERVER_REGION";
   // private static final String RECENTSERVER_GROUP = "RECENTSERVER_GROUP";
   // private static final String MAINFRAME_POSITION = "MAINFRAME_POSITION";

   // Internal Defaults
   private static String       DEFAULT_PREF_RECENTSERVER_CITY              = "";
   private static String       DEFAULT_PREF_RECENTSERVER_COUNTRY           = "";
   private static String       DEFAULT_PREF_RECENTSERVER_LIST              = "";
   private static int          DEFAULT_PREF_RECENTSERVER_LIST_LENGTH       = 5;
   private static String       DEFAULT_PREF_SERVERLIST_DATA                = "";
   private static String       DEFAULT_PREF_SERVERLIST_TIMESTAMP           = "0";
   private static int          DEFAULT_PREF_SERVERLIST_AUTOUPDATE          = 0;
   private static int          DEFAULT_PREF_SETTINGS_AUTOCONNECTMODE       = 0;
   private static int          DEFAULT_PREF_SETTINGS_AUTODISCONNECTMODE    = 0;
   private static int          DEFAULT_PREF_SETTINGS_TRACEDEBUG            = 0;
   private static int          DEFAULT_PREF_SETTINGS_TRACECMD              = 0;
   private static int          DEFAULT_PREF_SETTINGS_TRACEINIT             = 0;
   private static String       DEFAULT_PREF_SETTINGS_LOGFILE_NAME          = "~/.local/share/JNordVpnManager/JNordVpnManager.log";
   private static String       DEFAULT_PREF_SETTINGS_ADDONS_PATH           = "~/.local/share/JNordVpnManager/addons";
   private static int          DEFAULT_PREF_SETTINGS_LOGFILE_ACTIVE        = 0;
   private static int          DEFAULT_PREF_SETTINGS_CONSOLE_ACTIVE        = 0;
   private static int          DEFAULT_PREF_SETTINGS_COMMAMD_TIMEOUT       = 30;      // in seconds
   private static int          DEFAULT_PREF_SETTINGS_URLCONNECTION_TIMEOUT = 3000;    // in milliseconds
   private static int          DEFAULT_PREF_SETTINGS_MESSAGE_AUTOCLOSE     = 2;
   private static int          DEFAULT_PREF_SETTINGS_ACCOUNTREMINDER       = 31;
   private static String       DEFAULT_PREF_WORLDMAP_IMAGE                 = "HYP";
   private static String       DEFAULT_PREF_WORLDMAP_IMAGE_DISPLAY_MODE    = "OFF";

   // internal used current states (exported/imported)
   private static int          DEFAULT_PREF_SETTINGS_TIMERDEFAULTVALUE     = 5;        // in minutes
   private static String       DEFAULT_PREF_SETTINGS_COMMANDS_TOOLBAR      = Command.APP_PREF_AUTOCONNECT + ";" + Command.APP_PREF_AUTODISCONNECT + ";" + Command.VPN_CMD_RECONNECT + ";" + Command.VPN_SET_KILLSWITCH;
   private static String       DEFAULT_PREF_ALLOWLIST_DEACTIVATED          = "";

   // internal used current states (not exported/imported)
   private static int          DEFAULT_PREF_RECENTSERVER_REGION            = NordVPNEnumGroups.all_regions.getId();
   private static int          DEFAULT_PREF_RECENTSERVER_GROUP             = NordVPNEnumGroups.Standard_VPN_Servers.getId();
   private static int          DEFAULT_PREF_SETTINGS_COMPACTMODE           = 0;
   private static String       DEFAULT_PREF_SETTINGS_MAINFRAME_POSITION    = "";

   private static String       DEFAULT_SE_UI_THEME                         = "FlatMTArcDarkIJTheme";

   /**
    * Show the User Preferences Panel.
    * <p>
    * Dataset defining the UserPreference values.
    * <p>
    * Contains the panel field description by Id:
    * <ul>
    * <li>Label text</li>
    * <li>Field Type, where: "T" - Text field / "N[min,max,step]" - Integer with optional range / "B" - Boolean
    * (CheckBox)</li>
    * <li>Mnemonic (-1 - no KeyEvent)</li>
    * <li>Field length</li>
    * <li>Default value</li>
    * </ul>
    * 
    */
   public static void showUserPreferencesPanel()
   {
      Map<String, JSettingsPanelField> settingsPanelFieldsMap  = new HashMap<String, JSettingsPanelField>();

      // panel fields - editable by the user
      settingsPanelFieldsMap.put(ACCOUNTREMINDER, new JSettingsPanelField("Account Expiration Warning Days", "N[1,90,1]", -1, 2, StringFormat.int2String(DEFAULT_PREF_SETTINGS_ACCOUNTREMINDER, "#"), PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(ADDON_PATH, new JSettingsPanelField("Addons", "T", -1, 20, DEFAULT_PREF_SETTINGS_ADDONS_PATH, PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(AUTOCONNECTMODE, new JSettingsPanelField("Auto Connect on Program Start", "B", KeyEvent.VK_S, 1, StringFormat.int2String(DEFAULT_PREF_SETTINGS_AUTOCONNECTMODE, "#"), PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(AUTODISCONNECTMODE, new JSettingsPanelField("Auto Disconnect on Program Exit", "B", KeyEvent.VK_E, 1, StringFormat.int2String(DEFAULT_PREF_SETTINGS_AUTODISCONNECTMODE, "#"), PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(COMMAND_TIMEOUT, new JSettingsPanelField("Command Timeout (in seconds)", "N[5,99,1]", -1, 2, StringFormat.int2String(DEFAULT_PREF_SETTINGS_COMMAMD_TIMEOUT, "#"), PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(MESSAGE_AUTOCLOSE, new JSettingsPanelField("Auto Close Messages (in seconds)", "N[-1,99,1]", -1, 2, StringFormat.int2String(DEFAULT_PREF_SETTINGS_MESSAGE_AUTOCLOSE, "#"), PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(RECENTSERVER_CITY, new JSettingsPanelField("Recent Server", "T", KeyEvent.VK_S, 20, DEFAULT_PREF_RECENTSERVER_CITY, PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(RECENTSERVER_COUNTRY, new JSettingsPanelField("Recent Country", "T", KeyEvent.VK_C, 20, DEFAULT_PREF_RECENTSERVER_COUNTRY, PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(RECENTSERVER_LIST, new JSettingsPanelField("Recent Servers List", "T", -1, 20, DEFAULT_PREF_RECENTSERVER_LIST, PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(RECENTSERVER_LIST_LENGTH, new JSettingsPanelField("Recent Servers List Size", "N[1,10,1]", -1, 2, StringFormat.int2String(DEFAULT_PREF_RECENTSERVER_LIST_LENGTH, "#"), PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(URLCONNECTION_TIMEOUT, new JSettingsPanelField("URL Connection Timeout (in miliseconds)", "N[1000,99999,1000]", -1, 2, StringFormat.int2String(DEFAULT_PREF_SETTINGS_URLCONNECTION_TIMEOUT, "#"), PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(SERVERLIST_AUTOUPDATE, new JSettingsPanelField("Auto Update Server Data on Program Start", "N[0,99,1]", KeyEvent.VK_U, 2, StringFormat.int2String(DEFAULT_PREF_SERVERLIST_AUTOUPDATE, "#"), PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(SERVERLIST_DATA, new JSettingsPanelField("Server Data", "T", KeyEvent.VK_D, 20, DEFAULT_PREF_SERVERLIST_DATA, PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(SERVERLIST_TIMESTAMP, new JSettingsPanelField("Sync. Data Timestamp", "T", KeyEvent.VK_T, 10, DEFAULT_PREF_SERVERLIST_TIMESTAMP, PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(WORLDMAP_IMAGE, new JSettingsPanelField("Worldmap Image", "L[HYP,NE1]", -1, 1, DEFAULT_PREF_WORLDMAP_IMAGE, PREFERENCES_GENERAL));
      settingsPanelFieldsMap.put(WORLDMAP_IMAGE_DISPLAY_MODE, new JSettingsPanelField("Worldmap Show", "C[OFF,RGB,GREY]", -1, 1, DEFAULT_PREF_WORLDMAP_IMAGE_DISPLAY_MODE, PREFERENCES_GENERAL));

      settingsPanelFieldsMap.put(CONSOLE_ACTIVE, new JSettingsPanelField("Open Console at Program Start", "B", -1, 1, StringFormat.int2String(DEFAULT_PREF_SETTINGS_CONSOLE_ACTIVE, "#"), PREFERENCES_DEBUG));
      settingsPanelFieldsMap.put(LOGFILE_ACTIVE, new JSettingsPanelField("Write to Logfile", "B", KeyEvent.VK_W, 1, StringFormat.int2String(DEFAULT_PREF_SETTINGS_LOGFILE_ACTIVE, "#"), PREFERENCES_DEBUG));
      settingsPanelFieldsMap.put(LOGFILE_NAME, new JSettingsPanelField("Logfile", "T", KeyEvent.VK_F, 20, DEFAULT_PREF_SETTINGS_LOGFILE_NAME, PREFERENCES_DEBUG));
      settingsPanelFieldsMap.put(LOGFILE_TRACECMD, new JSettingsPanelField("Trace Command", "B", KeyEvent.VK_A, 1, StringFormat.int2String(DEFAULT_PREF_SETTINGS_TRACECMD, "#"), PREFERENCES_DEBUG));
      settingsPanelFieldsMap.put(LOGFILE_TRACEDEBUG, new JSettingsPanelField("Trace Debug", "B", KeyEvent.VK_B, 1, StringFormat.int2String(DEFAULT_PREF_SETTINGS_TRACEDEBUG, "#"), PREFERENCES_DEBUG));
      settingsPanelFieldsMap.put(LOGFILE_TRACEINIT, new JSettingsPanelField("Trace Init", "B", KeyEvent.VK_I, 1, StringFormat.int2String(DEFAULT_PREF_SETTINGS_TRACEINIT, "#"), PREFERENCES_DEBUG));

      settingsPanelFieldsMap.put(SE_UI_THEME, new JSettingsPanelField("UI Theme", "C[Default,FlatMTArcDarkIJTheme,FlatLightLaf,FlatArcOrangeIJTheme]", -1, 1, DEFAULT_SE_UI_THEME, PREFERENCES_SE));

      // add internal values (w/o panel fields, but part of managed dataset)
      settingsPanelFieldsMap.put(COMMANDS_TOOLBAR, null);
      settingsPanelFieldsMap.put(ALLOWLIST_DEACTIVATED, null);
      settingsPanelFieldsMap.put(TIMER_DEFAULT_VALUE, null);

      JUserPrefsDialog sp = new JUserPrefsDialog(Starter.getMainFrame(), "UserPreferences", settingsPanelFieldsMap);
      sp.getResult();
   }

   /**
    * Action "Export" User Preferences to a file.
    * @param fileName is the file name where to store the data.
    */
   public static boolean exportUserPreferences(String fileName, HashMap <String,String> hm)
   {
      Starter._m_logError.TraceDebug("Export User Preferences to file '" + fileName + "'.");

      try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, false)))
      {
         writer.write("INFO JNordVPN User Preferences Export File");
         writer.newLine();

         for (HashMap.Entry<String, String> entry : hm.entrySet())
         {
            String key = entry.getKey();
            String value = entry.getValue();
            String line = key + " " + value;
            writer.write(line);
            writer.newLine();
         }
      }
      catch (IOException e)
      {
         Starter._m_logError.LoggingExceptionAbend(10901, e);
         return false;
      }
      return true;
   }

   /**
    * Action "Import" User Preferences from a file.
    * @param fileName is the file name where to read the data.
    */
   public static HashMap <String, String> importUserPreferences(String fileName)
   {
      HashMap<String, String> hm = null;

      Starter._m_logError.TraceDebug("Import User Preferences from file '" + fileName + "'.");
      try (Stream<String> lines = Files.lines(Paths.get(fileName)))
      {
         hm = new HashMap<String, String>();
         int iLine = 0;
         for (String line : (Iterable<String>) lines::iterator)
         {
            iLine++;
            Pattern pattern = Pattern.compile("([^\\s]+)\\s+(.*)", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(line);
            boolean matchFound = matcher.find();
            if (matchFound)
            {
               hm.put(matcher.group(1), matcher.group(2));
            }
            else
            {
               Starter._m_logError.TraceDebug("Line '" + iLine + "' does not match the pattern [key value]!");
            }
         }
      }
      catch (IOException e)
      {
         Starter._m_logError.LoggingExceptionAbend(10901, e);
         hm = null;
      }
      
      return hm;
   }

   /*
    * Getter/Setter Methods to access the User Data...
    */
   public static String getServerListData()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String serverList = prefsMainNode.get("ServerList.Data", DEFAULT_PREF_SERVERLIST_DATA);

      return serverList;
   }

   public static void setServerListData(String serverList)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("ServerList.Data", serverList);

      return;
   }

   public static int getServerListAutoUpdate()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int serverListAutoUpdate = prefsSettingsNode.getInt("ServerList.AutoUpdate", DEFAULT_PREF_SERVERLIST_AUTOUPDATE);

      return serverListAutoUpdate;
   }

   public static void setServerListAutoUpdate(int serverListAutoUpdate)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("ServerList.AutoUpdate", serverListAutoUpdate);

      return;
   }

   public static String getServerListTimestamp()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String city = prefsMainNode.get("ServerList.Timestamp", DEFAULT_PREF_SERVERLIST_TIMESTAMP);

      return city;
   }

   public static void setServerListTimestamp(String timestamp)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("ServerList.Timestamp", timestamp);

      return;
   }

   public static String getRecentServerCity()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String city = prefsMainNode.get("RecentServer.City", DEFAULT_PREF_RECENTSERVER_CITY);

      return city;
   }

   public static void setRecentServerCity(String city)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("RecentServer.City", city);

      return;
   }

   public static String getRecentServerCountry()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String country = prefsMainNode.get("RecentServer.Country", DEFAULT_PREF_RECENTSERVER_COUNTRY);

      return country;
   }

   public static void setRecentServerCountry(String country)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("RecentServer.Country", country);

      return;
   }

   public static int getRecentServerRegion()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      int recentServerRegion = prefsMainNode.getInt("RecentServer.Region", DEFAULT_PREF_RECENTSERVER_REGION);

      return recentServerRegion;
   }

   public static void setRecentServerRegion(int recentServerRegion)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.putInt("RecentServer.Region", recentServerRegion);

      return;
   }

   public static int getRecentServerGroup()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      int recentServerGroup = prefsMainNode.getInt("RecentServer.Group", DEFAULT_PREF_RECENTSERVER_GROUP);

      return recentServerGroup;
   }

   public static void setRecentServerGroup(int recentServerGroup)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.putInt("RecentServer.Group", recentServerGroup);

      return;
   }

   public static int getCompactMode()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int compactMode = prefsSettingsNode.getInt("CompactMode", DEFAULT_PREF_SETTINGS_COMPACTMODE);

      return compactMode;
   }

   public static void setCompactMode(int compactMode)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("CompactMode", compactMode);

      return;
   }

   public static Point getMainframePosition()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      String sMainframePosition = prefsSettingsNode.get("MainframePosition", DEFAULT_PREF_SETTINGS_MAINFRAME_POSITION);
      if (null == sMainframePosition) return null;
      String[] saVal = sMainframePosition.split(";");
      try
      {
         return new Point(Integer.parseInt(saVal[0]), Integer.parseInt(saVal[1]));
      }
      catch (Exception e)
      {
         return null;
      }
   }

   public static void setMainframePosition(Point mainframePosition)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.put("MainframePosition", StringFormat.int2String(mainframePosition.x, "0") + ";" + StringFormat.int2String(mainframePosition.y, "0"));

      return;
   }
   public static void setMainframePosition(String mainframePosition)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.put("MainframePosition", mainframePosition);

      return;
   }

   public static int getMessageAutoclose()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int messageAutoclose = prefsSettingsNode.getInt("MessageAutoclose", DEFAULT_PREF_SETTINGS_MESSAGE_AUTOCLOSE);

      return messageAutoclose;
   }

   public static void setMessageAutoclose(int messageAutoclose)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("MessageAutoclose", messageAutoclose);

      return;
   }

   public static int getAutoConnectMode()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int autoConnectMode = prefsSettingsNode.getInt("AutoConnectMode", DEFAULT_PREF_SETTINGS_AUTOCONNECTMODE);

      return autoConnectMode;
   }

   public static void setAutoConnectMode(int autoConnectMode)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("AutoConnectMode", autoConnectMode);
      GuiCommandsToolBar.updateCommand(Command.APP_PREF_AUTOCONNECT);

      return;
   }

   public static int getAutoDisConnectMode()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int autoConnectMode = prefsSettingsNode.getInt("AutoDisConnectMode", DEFAULT_PREF_SETTINGS_AUTODISCONNECTMODE);

      return autoConnectMode;
   }

   public static void setAutoDisConnectMode(int autoDisConnectMode)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("AutoDisConnectMode", autoDisConnectMode);
      GuiCommandsToolBar.updateCommand(Command.APP_PREF_AUTODISCONNECT);

      return;
   }

   public static String getRecentServerList()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String recentServerList = prefsMainNode.get("RecentServer.List", DEFAULT_PREF_RECENTSERVER_LIST);

      return recentServerList;
   }

   public static void setRecentServerList(String list)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("RecentServer.List", list);

      return;
   }

   public static int getRecentServerListLength()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      int recentServerListLength = prefsMainNode.getInt("RecentServer.List.Length", DEFAULT_PREF_RECENTSERVER_LIST_LENGTH);

      return recentServerListLength;
   }

   public static void setRecentServerListLength(int listLength)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.putInt("RecentServer.List.Length", listLength);

      return;
   }

   public static String getFavoritesServerList()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String favoritesServerList = prefsMainNode.get("FavoritesServer.List", DEFAULT_PREF_RECENTSERVER_LIST);

      return favoritesServerList;
   }

   public static void setFavoritesServerList(String list)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("FavoritesServer.List", list);

      return;
   }

   public static int getFavoritesServerListLength()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      int favoritesServerListLength = prefsMainNode.getInt("FavoritesServer.List.Length", DEFAULT_PREF_RECENTSERVER_LIST_LENGTH);

      return favoritesServerListLength;
   }

   public static void setFavoritesServerListLength(int listLength)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.putInt("FavoritesServer.List.Length", listLength);

      return;
   }

   public static int getTraceInit()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int traceInit = prefsSettingsNode.getInt("Trace.Init", DEFAULT_PREF_SETTINGS_TRACEINIT);

      return traceInit;
   }

   public static void setTraceInit(int traceInit)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("Trace.Init", traceInit);

      return;
   }

   public static int getTraceCmd()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int traceCmd = prefsSettingsNode.getInt("Trace.Cmd", DEFAULT_PREF_SETTINGS_TRACECMD);

      return traceCmd;
   }

   public static void setTraceCmd(int traceCmd)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("Trace.Cmd", traceCmd);

      return;
   }

   public static int getTraceDebug()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int traceDebug = prefsSettingsNode.getInt("Trace.Debug", DEFAULT_PREF_SETTINGS_TRACEDEBUG);

      return traceDebug;
   }

   public static void setTraceDebug(int traceDebug)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("Trace.Debug", traceDebug);

      return;
   }

   public static String getLogfileName()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      String logfileName = prefsSettingsNode.get("Logfile.Name", DEFAULT_PREF_SETTINGS_LOGFILE_NAME);

      return logfileName.replaceFirst("^~", System.getProperty("user.home"));
   }

   public static void setLogfileName(String logfileName)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.put("Logfile.Name", logfileName.replaceFirst("^~", System.getProperty("user.home")));

      return;
   }

   public static int isLogfileActive()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int writeLogfile = prefsSettingsNode.getInt("Logfile.Active", DEFAULT_PREF_SETTINGS_LOGFILE_ACTIVE);

      return writeLogfile;
   }

   public static void setLogfileActive(int logfileActive)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("Logfile.Active", logfileActive);
      Starter._m_logError.setLogFileActive((1 == logfileActive));

      return;
   }

   public static int isConsoleActive()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int consoleActive = prefsSettingsNode.getInt("Console.ActiveOnProgramStart", DEFAULT_PREF_SETTINGS_CONSOLE_ACTIVE);

      return consoleActive;
   }

   public static void setConsoleActive(int consoleActive)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("Console.ActiveOnProgramStart", consoleActive);

      return;
   }

   public static int getCommandTimeout()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int commandTimeout = prefsSettingsNode.getInt("Command.Timeout", DEFAULT_PREF_SETTINGS_COMMAMD_TIMEOUT);

      return commandTimeout;
   }

   public static void setCommandTimeout(int commandTimeout)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("Command.Timeout", commandTimeout);

      return;
   }

   public static int getURLConnectionTimeout()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int urlConnectionTimeout = prefsSettingsNode.getInt("URLConnection.Timeout", DEFAULT_PREF_SETTINGS_URLCONNECTION_TIMEOUT);

      return urlConnectionTimeout;
   }

   public static void setURLConnectionTimeout(int urlConnectionTimeout)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("URLConnection.Timeout", urlConnectionTimeout);

      return;
   }

   public static int getAccountReminder()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int accountReminder = prefsSettingsNode.getInt("Account.Reminder", DEFAULT_PREF_SETTINGS_ACCOUNTREMINDER);

      return accountReminder;
   }

   public static void setAccountReminder(int accountReminder)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("Account.Reminder", accountReminder);

      return;
   }
   public static void resetAccountReminder()
   {
      setAccountReminder(DEFAULT_PREF_SETTINGS_ACCOUNTREMINDER);
   }

   public static String getAddonsPath()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      String addonsPath = prefsSettingsNode.get("Addons.Path", DEFAULT_PREF_SETTINGS_ADDONS_PATH);

      return addonsPath.replaceFirst("^~", System.getProperty("user.home"));
   }

   public static void setAddonsPath(String addonsPath)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.put("Addons.Path", addonsPath.replaceFirst("^~", System.getProperty("user.home")));

      return;
   }

   public static String getCommandsToolbarIds()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      String commandsToolbar = prefsSettingsNode.get("CommandsToolbar", DEFAULT_PREF_SETTINGS_COMMANDS_TOOLBAR);

      return commandsToolbar;
   }

   public static void setCommandsToolbarIds(String commandsToolbar)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.put("CommandsToolbar", commandsToolbar);

      return;
   }

   public static int getTimerDefaultValue()
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      int timerDefaultValue = prefsSettingsNode.getInt("Timer.Defaultvalue", DEFAULT_PREF_SETTINGS_TIMERDEFAULTVALUE);

      return timerDefaultValue;
   }

   public static void setTimerDefaultValue(int timerDefaultValue)
   {
      Preferences prefsSettingsNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/Settings");
      prefsSettingsNode.putInt("Timer.Defaultvalue", timerDefaultValue);

      return;
   }

   public static String getAllowListDeactivated()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String allowListDeactivated = prefsMainNode.get("AllowList.Deactivated", DEFAULT_PREF_ALLOWLIST_DEACTIVATED);

      return allowListDeactivated;
   }

   public static void setAllowListDeactivated(String allowListDeactivated)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("AllowList.Deactivated", allowListDeactivated);

      return;
   }

   public static String getWorldmapImage()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String image = prefsMainNode.get("Worldmap.Image", DEFAULT_PREF_WORLDMAP_IMAGE);

      return image;
   }

   public static void setWorldmapImage(String image)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("Worldmap.Image", image);

      return;
   }

   public static String getWorldmapImageDisplayMode()
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      String mode = prefsMainNode.get("Worldmap.ImageMode", DEFAULT_PREF_WORLDMAP_IMAGE_DISPLAY_MODE);

      return mode;
   }

   public static void setWorldmapImageDisplayMode(String mode)
   {
      Preferences prefsMainNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager");
      prefsMainNode.put("Worldmap.ImageMode", mode);

      return;
   }

   public static String getSeUiTheme()
   {
      Preferences prefsSeNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/SE");
      String theme = prefsSeNode.get("UI.Theme", DEFAULT_SE_UI_THEME);

      return theme;
   }

   public static void setSeUiTheme(String theme)
   {
      Preferences prefsSeNode = Preferences.userRoot().node("com/mr/apps/JNordVpnManager/SE");
      prefsSeNode.put("UI.Theme", theme);

      return;
   }

   /**
    * Get a data set with all User Preferences data
    * @return the dataset with all user preferences data.
    */
   public static HashMap <String,String> getUserPreferencesDataSet()
   {
      HashMap <String,String> hm = new HashMap <String,String>();
      // panel values
      hm.put(RECENTSERVER_CITY, getRecentServerCity());
      hm.put(RECENTSERVER_COUNTRY, getRecentServerCountry());
      hm.put(RECENTSERVER_LIST, getRecentServerList());
      hm.put(RECENTSERVER_LIST_LENGTH, StringFormat.int2String(getRecentServerListLength(), "#"));
      hm.put(SERVERLIST_DATA, getServerListData());
      hm.put(SERVERLIST_TIMESTAMP, getServerListTimestamp());
      hm.put(SERVERLIST_AUTOUPDATE, StringFormat.int2String(getServerListAutoUpdate(), "#"));
      hm.put(AUTOCONNECTMODE, StringFormat.int2String(getAutoConnectMode(), "#"));
      hm.put(AUTODISCONNECTMODE, StringFormat.int2String(getAutoDisConnectMode(), "#"));
      hm.put(LOGFILE_TRACEDEBUG, StringFormat.int2String(getTraceDebug(), "#"));
      hm.put(LOGFILE_TRACECMD, StringFormat.int2String(getTraceCmd(), "#"));
      hm.put(LOGFILE_TRACEINIT, StringFormat.int2String(getTraceInit(), "#"));
      hm.put(LOGFILE_NAME, getLogfileName());
      hm.put(LOGFILE_ACTIVE, StringFormat.int2String(isLogfileActive(), "#"));
      hm.put(COMMAND_TIMEOUT, StringFormat.int2String(getCommandTimeout(), "#"));
      hm.put(URLCONNECTION_TIMEOUT, StringFormat.int2String(getURLConnectionTimeout(), "#"));
      hm.put(CONSOLE_ACTIVE, StringFormat.int2String(isConsoleActive(), "#"));
      hm.put(MESSAGE_AUTOCLOSE, StringFormat.int2String(getMessageAutoclose(), "#"));
      hm.put(ACCOUNTREMINDER, StringFormat.int2String(getAccountReminder(), "#"));
      hm.put(ADDON_PATH, getAddonsPath());
      hm.put(WORLDMAP_IMAGE, getWorldmapImage());
      hm.put(WORLDMAP_IMAGE_DISPLAY_MODE, getWorldmapImageDisplayMode());
      hm.put(SE_UI_THEME, getSeUiTheme());

      // internal values
      hm.put(TIMER_DEFAULT_VALUE, StringFormat.int2String(getTimerDefaultValue(), "#"));
      hm.put(ALLOWLIST_DEACTIVATED, getAllowListDeactivated());
      hm.put(COMMANDS_TOOLBAR, getCommandsToolbarIds());

// not part of the dataset (internal values)
//    hm.put(RECENTSERVER_REGION, StringFormat.int2String(getRecentServerRegion(), "#"));
//    hm.put(RECENTSERVER_GROUP, StringFormat.int2String(getRecentServerGroup(), "#"));
//    hm.put(COMPACTMODE, StringFormat.int2String(getCompactMode(), "#"));
//    hm.put(MAINFRAME_POSITION, getMainframePosition());

      return hm;
   }

   /**
    * Set User Preferences data with dataset values
    * @param hm is the data set with the new values
    */
   public static void setUserPreferencesDataSet(HashMap <String,String> hm)
   {
      if (null == hm)
      {
         return;
      }

      Starter._m_logError.TraceDebug("Save all Preference values to UserPrefs:");
      for (HashMap.Entry<String, String> entry : hm.entrySet())
      {
         String key = entry.getKey();
         String value = entry.getValue();
         Starter._m_logError.TraceDebug(key + ": " + value);
      }

      setServerListData(hm.get(SERVERLIST_DATA));
      setServerListTimestamp(hm.get(SERVERLIST_TIMESTAMP));
      setServerListAutoUpdate(Integer.valueOf(hm.get(SERVERLIST_AUTOUPDATE)));
      setRecentServerCity(hm.get(RECENTSERVER_CITY));
      setRecentServerCountry(hm.get(RECENTSERVER_COUNTRY));
      setAutoConnectMode(Integer.valueOf(hm.get(AUTOCONNECTMODE)));
      setAutoDisConnectMode(Integer.valueOf(hm.get(AUTODISCONNECTMODE)));
      setRecentServerListLength(Integer.valueOf(hm.get(RECENTSERVER_LIST_LENGTH)));
      setTraceDebug(Integer.valueOf(hm.get(LOGFILE_TRACEDEBUG)));
      setTraceInit(Integer.valueOf(hm.get(LOGFILE_TRACEINIT)));
      setTraceCmd(Integer.valueOf(hm.get(LOGFILE_TRACECMD)));
      setLogfileActive(Integer.valueOf(hm.get(LOGFILE_ACTIVE)));
      setLogfileName(hm.get(LOGFILE_NAME));
      setCommandTimeout(Integer.valueOf(hm.get(COMMAND_TIMEOUT)));
      setURLConnectionTimeout(Integer.valueOf(hm.get(URLCONNECTION_TIMEOUT)));
      setConsoleActive(Integer.valueOf(hm.get(CONSOLE_ACTIVE)));
      setMessageAutoclose(Integer.valueOf(hm.get(MESSAGE_AUTOCLOSE)));
      setTimerDefaultValue(Integer.valueOf(hm.get(TIMER_DEFAULT_VALUE)));
      setAllowListDeactivated(hm.get(ALLOWLIST_DEACTIVATED));
      setSeUiTheme(hm.get(SE_UI_THEME));

//      setRecentServerRegion(Integer.valueOf(hm.get(RECENTSERVER_REGION)));
//      setRecentServerGroup(Integer.valueOf(hm.get(RECENTSERVER_GROUP)));
//      setCompactMode(Integer.valueOf(hm.get(COMPACTMODE)));
//      setMainframePosition(hm.get(MAINFRAME_POSITION));

      // Value changes that requires GUI Updates
      String sCurrentList = getRecentServerList();
      String sNewList = hm.get(RECENTSERVER_LIST);
      if (false == sCurrentList.equals(sNewList))
      {
         setRecentServerList(sNewList);
         GuiMenuBar.addToMenuRecentServerListItems(null);
      }
      //
      int sCurrentAccountReminder = getAccountReminder();
      int iNewAccountReminder = Integer.valueOf(hm.get(ACCOUNTREMINDER));
      if (sCurrentAccountReminder != iNewAccountReminder)
      {
         setAccountReminder(iNewAccountReminder);
         GuiMenuBar.updateAccountReminder();
      }
      //
      String sCurrentAddonPath = getAddonsPath();
      String sNewAddonPath = hm.get(ADDON_PATH);
      if (false == sCurrentAddonPath.equals(sNewAddonPath))
      {
         // add changed add-ons classpath !! ok only if the selected path contains a valid add-on library!!
         if (true == CallCommand.initClassLoader(sNewAddonPath))
         {
            setAddonsPath(sNewAddonPath);
         }
      }
      //
      String sCommandsToolbarIds = getCommandsToolbarIds();
      String sNewCommandsToolbarIds = hm.get(COMMANDS_TOOLBAR);
      if (false == sCommandsToolbarIds.equals(sNewCommandsToolbarIds))
      {
         setCommandsToolbarIds(hm.get(COMMANDS_TOOLBAR));
         GuiConnectLine.rebuildCommandsToolbar();
      }

      String sWorldmapImage = getWorldmapImage();
      String sNewWorldmapImage = hm.get(WORLDMAP_IMAGE);
      String sWorldmapImageDisplayMode = getWorldmapImageDisplayMode();
      String sNewWorldmapImageDisplayMode = hm.get(WORLDMAP_IMAGE_DISPLAY_MODE);
      if (false == sWorldmapImage.equals(sNewWorldmapImage))
      {
         setWorldmapImage(sNewWorldmapImage);
         setWorldmapImageDisplayMode(sNewWorldmapImageDisplayMode);
         sWorldmapImageDisplayMode = sNewWorldmapImageDisplayMode;
         UtilMapGeneration.changeCurrentWorldmapImageLayer(sNewWorldmapImage, sWorldmapImageDisplayMode);
      }

      if (false == sWorldmapImageDisplayMode.equals(sNewWorldmapImageDisplayMode))
      {
         setWorldmapImageDisplayMode(sNewWorldmapImageDisplayMode);
         UtilMapGeneration.changeCurrentWorldmapImageLayer(sNewWorldmapImage, sNewWorldmapImageDisplayMode);
      }

   }

   /**
    * Reset User Preferences to their default values
    */
   public static void resetUserPreferenceValues()
   {
      Starter._m_logError.TraceDebug("Reset all User Preference values.");

      setServerListAutoUpdate(DEFAULT_PREF_SERVERLIST_AUTOUPDATE);
      setServerListData(DEFAULT_PREF_SERVERLIST_DATA);
      setServerListTimestamp(DEFAULT_PREF_SERVERLIST_TIMESTAMP);
      setRecentServerCity(DEFAULT_PREF_RECENTSERVER_CITY);
      setRecentServerCountry(DEFAULT_PREF_RECENTSERVER_COUNTRY);
      setRecentServerRegion(DEFAULT_PREF_RECENTSERVER_REGION);
      setRecentServerGroup(DEFAULT_PREF_RECENTSERVER_GROUP);
      setCompactMode(DEFAULT_PREF_SETTINGS_COMPACTMODE);
      setMainframePosition(DEFAULT_PREF_SETTINGS_MAINFRAME_POSITION);
      setAutoConnectMode(DEFAULT_PREF_SETTINGS_AUTOCONNECTMODE);
      setAutoDisConnectMode(DEFAULT_PREF_SETTINGS_AUTODISCONNECTMODE);
      setRecentServerList(DEFAULT_PREF_RECENTSERVER_LIST);
      setRecentServerListLength(DEFAULT_PREF_RECENTSERVER_LIST_LENGTH);
      setTraceDebug(DEFAULT_PREF_SETTINGS_TRACEDEBUG);
      setTraceInit(DEFAULT_PREF_SETTINGS_TRACEINIT);
      setTraceCmd(DEFAULT_PREF_SETTINGS_TRACECMD);
      setLogfileActive(DEFAULT_PREF_SETTINGS_LOGFILE_ACTIVE);
      setLogfileName(DEFAULT_PREF_SETTINGS_LOGFILE_NAME);
      setCommandTimeout(DEFAULT_PREF_SETTINGS_COMMAMD_TIMEOUT);
      setConsoleActive(DEFAULT_PREF_SETTINGS_CONSOLE_ACTIVE);
      setMessageAutoclose(DEFAULT_PREF_SETTINGS_MESSAGE_AUTOCLOSE);
      setWorldmapImage(DEFAULT_PREF_WORLDMAP_IMAGE);
      setWorldmapImageDisplayMode(DEFAULT_PREF_WORLDMAP_IMAGE_DISPLAY_MODE);
      setSeUiTheme(DEFAULT_SE_UI_THEME);
   }
}
