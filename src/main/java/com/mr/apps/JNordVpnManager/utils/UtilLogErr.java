/* Copyright (C) 2024 com.mr.apps - All Rights Reserved
 * You may use, distribute and modify this code under the
 * terms of the “Commons Clause” License Condition v1.0 and the
 * Common Development and Distribution License 1.0.
 *
 * You should have received a copy of the “Commons Clause” license with
 * this file. If not, please visit: https://github.com/com-mr-apps/JNordVpnManager
 */
package com.mr.apps.JNordVpnManager.utils;

import java.io.*;
import java.nio.charset.Charset;

import com.mr.apps.JNordVpnManager.Starter;
import com.mr.apps.JNordVpnManager.gui.dialog.JCustomConsole;
import com.mr.apps.JNordVpnManager.gui.dialog.JModalDialog;
import com.mr.apps.JNordVpnManager.utils.String.StringFormat;

/**
 * This class is a common error and message logging utility for com.mr.apps applications. The constructor gets a file
 * handler to the log file and the [optional] trace settings flags.
 * <P>
 * We differ between [Debug]Trace output and messages. The messages have the format:
 * <P>
 * 
 * <PRE>
 * [&lt;type&gt;] &lt;classification&gt; (rc=&lt;msgNb&gt;): &lt;short message&gt;
 * + &lt;long messages
 * + ...&gt;
 * </PRE>
 * 
 * where:
 * <ul>
 * <li>type - is one of the [severity] types: Info (1,2), Warning (3), Error (4), Fatal Error (5).</li>
 * <li>classification - is a fix classification text only for common messages upwards 10000.</li>
 * <li>msgNb - is the message number. Common messages starts with 10000.</li>
 * <li>short message - is a one line short message.</li>
 * <li>long message - is the multiple line message text (prefixed by a + sign).</li>
 * </ul>
 * <P>
 * In case of Fatal Error [a not recoverable error], the main application method Starter.cleanupAndExit() is called, to
 * force the program termination.<br>
 * Logging information is written to the [optionally specified] log file on disk, parallel [if activated] the output is also written
 * to the console [stdout or console window].<br>
 * Environment variables (possibly overwritten by GUI settings):
 * <ul>
 * <it>COM_MR_APPS_TRACE - Trace settings [off|dbg,cmd,ini]</it>
 * <it>COM_MR_APPS_LOGFILE - if set to a file name, activates an additional log-file output
 * or the fallback file name for the logging file</it>
 * </ul>
 */

public class UtilLogErr
{
   public static final String      TRACE_Off              = "off";
   public static final String      TRACE_Debug            = "dbg";
   public static final String      TRACE_Cmd              = "cmd";
   public static final String      TRACE_Init             = "ini";
   private static final String     FULL_TRACE_SETTINGS    = "ini;dbg;cmd";         // full list of possible tracing settings
   private static final String     DEFAULT_TRACE_SETTINGS = TRACE_Off;             // default for trace settings
   private static final String     DEFAULT_FILE_ENCODING  = "UTF-8";

   private static boolean          m_bConsoleOutput       = false;
   private static FileOutputStream m_stdoutPipe           = null;
   private static FileOutputStream m_stderrPipe           = null;

   private boolean                 m_bwLogfileIsActive    = false;
   private BufferedWriter          m_bwLogfile            = null;
   private String                  m_sErrorLogFileName    = null;
   private String                  m_sFileEncoding        = null;
   private String                  m_traceSettings        = DEFAULT_TRACE_SETTINGS;
   private int                     m_lastErrorCode        = 0;
   private String                  m_lastErrorMsg         = "";
   private int                     m_nbErrors             = 0;
   private int                     m_nbWarnings           = 0;
   private boolean                 m_fatalError           = false;
   private long                    m_appStartTime         = System.currentTimeMillis();
   private long                    m_curStartTime         = System.currentTimeMillis();

   /**
    * Constructor for the Common Logging+Error Class
    * 
    * @param sErrorLogFileName
    *           is the name of the error log file name. The environment variable (if set)
    *           <CODE>COM_MR_APPS_LOGGING</CODE> overwrites this parameter to set the logging target(s).
    * @param sFileEncoding
    *           is the file encoding. If <CODE>null</CODE>, the default is taken.
    * @param sTraceSettings
    *           is the trace settings flag. If <CODE>null</CODE>, the value is taken from the
    *           <CODE>COM_MR_APPS_TRACE</CODE> environment variable.
    */
   public UtilLogErr(String sErrorLogFileName, String sFileEncoding, String sTraceSettings, boolean logfileIsActive)
   {
      m_bwLogfileIsActive = false;
      m_bwLogfile = null;
      m_sErrorLogFileName = null;

      m_fatalError = false;
      m_lastErrorCode = 0;
      m_lastErrorMsg = "";
      m_nbErrors = 0;
      m_nbWarnings = 0;

      if ((sFileEncoding == null) || (sFileEncoding.length() <= 0))
      {
         sFileEncoding = m_sFileEncoding = DEFAULT_FILE_ENCODING;
      }
      else
      {
         m_sFileEncoding = sFileEncoding;
      }

      // set log variables
      String traceValue = System.getenv("COM_MR_APPS_TRACE");
      if (traceValue == null)
      {
         traceValue = sTraceSettings;
      }

      if (traceValue == null)
      {
//         m_traceSettings = DEFAULT_TRACE_SETTINGS;
         syncTraceFlags();
      }
      else
      {
         m_traceSettings = (traceValue.equalsIgnoreCase("full") == true) ? FULL_TRACE_SETTINGS : traceValue;
      }
      m_traceSettings += (false == m_traceSettings.endsWith(";")) ? ";" : "";

      String envVar = System.getenv("COM_MR_APPS_LOGFILE");
      if (envVar != null)
      {
         if (envVar.equalsIgnoreCase("console"))
         {
            // additional output to console
            m_bConsoleOutput = true;
         }
         else if ((envVar.equalsIgnoreCase("stdout")) ||
                  (envVar.equalsIgnoreCase("stderr")))
           {
              // additional output to stdout
              m_bConsoleOutput = false;
              sErrorLogFileName = null;
           }
         else
         {
            // use COM_MR_APPS_LOGFILE as output filename
            sErrorLogFileName = envVar;
         }
      }

      if (true == m_bConsoleOutput)
      {
         // Redirect stdout and stderr to the named pipes
         String stdout_pipe = JCustomConsole.CONSOLE_STDOUT_PIPE;
         String stderr_pipe = JCustomConsole.CONSOLE_STDERR_PIPE;

         try
         {
            m_stdoutPipe = new FileOutputStream(stdout_pipe);
            m_stderrPipe = new FileOutputStream(stderr_pipe);

            System.setOut(new PrintStream(m_stdoutPipe));
            System.setErr(new PrintStream(m_stderrPipe));
            m_stdoutPipe.flush();
            m_stderrPipe.flush();
         }
         catch (FileNotFoundException e)
         {
            e.printStackTrace();
         }
         catch (SecurityException e)
         {
            e.printStackTrace();
         }
         catch (IOException e)
         {
            e.printStackTrace();
         }
      }

      if ((sErrorLogFileName != null) && (sErrorLogFileName.length() > 0))
      {
         sErrorLogFileName = sErrorLogFileName.replaceFirst("^~", System.getProperty("user.home"));
         try
         {
            // check, if log file already exists
            File fLog = new File (sErrorLogFileName).getCanonicalFile();
            if (fLog.exists())
            {
               if (false == fLog.delete())
               {
                  // existing logfile cannot be deleted -> reset logfile name and redirect output to stdout
                  LoggingWarning(10900, 
                        "Cannot delete log file",
                        "Error on delete old log file=" + sErrorLogFileName + "<. Output redireced to console.");
                  sErrorLogFileName = null;
               }
            }

            if (sErrorLogFileName != null)
            {
               // check if path exists - if not, create
               String sErrLogPath = new File(sErrorLogFileName).getParent();
               File fpErrLogPath = new File(sErrLogPath);
               if (!fpErrLogPath.exists())
               {
                  // generate the directory
                  fpErrLogPath.mkdirs();
               }

               // force UTF-8 in case of ASCII/ISO
               sFileEncoding = ((sFileEncoding.equalsIgnoreCase("US-ASCII")) || (sFileEncoding.equalsIgnoreCase("ISO-8859-1"))) ? "UTF-8" : m_sFileEncoding;

               // open log file
               FileOutputStream FOStream = new FileOutputStream(sErrorLogFileName);
               OutputStreamWriter osw = new OutputStreamWriter(FOStream, sFileEncoding);
               m_bwLogfile = new BufferedWriter(osw);
               m_sErrorLogFileName = sErrorLogFileName;
               m_bwLogfileIsActive = logfileIsActive;
            }
         }
         catch (IOException e)
         {
            // Log file could not be opened. Redirect output of logs and errors to stdout.
            LoggingWarning(10900, 
                  "Cannot open log file",
                  "Error on open log file=" + sErrorLogFileName + "<. Output redireced to console.");
         }
      }

      // output after opening log file
      if (traceValue != null)
      {
         LoggingInfo("Environment variable COM_MR_APPS_TRACE=" + traceValue + "<.");
      }

      if ((null != sErrorLogFileName) && (sErrorLogFileName.endsWith(".testlog") == false))
      {
         // "..._JUnit.testlog" is the log file extension for the JUnit test cases. 
         // Don't output info for test cases, because it causes differences to the references 
         LoggingInfo("Log file name=" + sErrorLogFileName + "< [" + m_sFileEncoding + "] - Logging " + ((m_bwLogfileIsActive) ? "enabled" : "disabled"));
      }
   }

   public void shutdownErrorHandling()
   {
      try
      {
         if (null != m_stderrPipe)
         {
            sendConsoleCommand(JCustomConsole.CONSOLE_CMD_EXIT);
         }
         if (null != m_stdoutPipe) m_stdoutPipe.close();
         if (null != m_stderrPipe) m_stderrPipe.close();

         File fp = new File(JCustomConsole.CONSOLE_STDOUT_PIPE);
         fp.deleteOnExit();
         fp = new File(JCustomConsole.CONSOLE_STDERR_PIPE);
         fp.deleteOnExit();
      }
      catch (IOException e)
      {
      }
   }

   public void flushErrorHandling()
   {
      try
      {
         if (null != m_stdoutPipe) m_stdoutPipe.flush();
         if (null != m_stderrPipe) m_stderrPipe.flush();
      }
      catch (IOException e)
      {
      }
   }

   public void sendConsoleCommand(String cmd)
   {
      if (null != m_stderrPipe)
      {
         cmd += "\n";
         try
         {
            m_stderrPipe.write(cmd.getBytes());
            m_stderrPipe.flush();
         }
         catch (IOException e)
         {
         }
      }
   }

   public boolean syncTraceFlags()
   {
      boolean rc;
      rc = (1 == UtilPrefs.getTraceDebug()) ? enableTraceFlag(UtilLogErr.TRACE_Debug) : disableTraceFlag(UtilLogErr.TRACE_Debug);
      rc = (1 == UtilPrefs.getTraceCmd()) ? enableTraceFlag(UtilLogErr.TRACE_Cmd) : disableTraceFlag(UtilLogErr.TRACE_Cmd);
      rc = (1 == UtilPrefs.getTraceInit()) ? enableTraceFlag(UtilLogErr.TRACE_Init) : disableTraceFlag(UtilLogErr.TRACE_Init);
      return rc; // not used - just to suppress compiler warnings
   }

   /** 
    * Set the trace flags.
    * @param sTraceSettings the current set trace flags.
    */
   public void setTraceFlags (String sTraceSettings)
   {
      if (sTraceSettings != null)
      {
         m_traceSettings = (sTraceSettings.equalsIgnoreCase("full") == true) ? FULL_TRACE_SETTINGS : sTraceSettings;
      }
      else
      {
         m_traceSettings = DEFAULT_TRACE_SETTINGS;
      }
   }

   /**
    * Enable one specific trace flag.
    * 
    * @param flag
    *           is the trace flag to activate
    */
   public boolean enableTraceFlag(String flag)
   {
      if (isTraceFlagSet(flag)) return true;
      if (m_traceSettings.equals(TRACE_Off)) m_traceSettings = "";
      m_traceSettings += flag + ";";
      return true;
   }

   /**
    * Disable one specific trace flag.
    * 
    * @param flag
    *           is the trace flag to deactivate
    */
   public boolean disableTraceFlag(String flag)
   {
      if (!isTraceFlagSet(flag)) return true;
      m_traceSettings = m_traceSettings.replace(flag + ";", "");
      if (m_traceSettings.isBlank()) m_traceSettings = TRACE_Off;
      return true;
   }

   /** 
    * Get the trace flags.
    * @return the current set trace flags.
    */
   public String getTraceFlags ()
   {
      if (m_traceSettings == null)
      {
         return "";
      }
      else
      {
         return m_traceSettings;
      }
   }

   /** 
    * Check if any trace is set.
    * @return <CODE>true</CODE> if any trace flag is set.
    */
   public boolean isTraceActive ()
   {
      if ((m_traceSettings == null) || (m_traceSettings.length() <= 0) || (m_traceSettings.equals(TRACE_Off) == true))
      {
         return false;
      }
      else
      {
         return true;
      }
   }

   /** 
    * Check the trace flag.
    * @param sTraceFlag the trace flag to be checked.
    * @return <CODE>true</CODE> if this trace flag is set.
    */
   public boolean isTraceFlagSet (String  sTraceFlag)
   {
      if ((m_traceSettings == null) || (m_traceSettings.length() <= 0))
      {
         return false;
      }
      else
      {
         return m_traceSettings.contains(sTraceFlag);
      }
   }

   /**
    * Get the Character Set for File Encoding<p>
    * 
    * @param sDefault is the (system) default to be used in case of an error. If <CODE>null</CODE>, also the system default locale is used.  
    * @return the file encoding charset
    */
   public Charset getFileEncodingCharset (Charset sDefault)
   {
      Charset rcCharset = (sDefault == null) ? Charset.defaultCharset() : sDefault;
      
      try
      {
         rcCharset = Charset.forName(m_sFileEncoding);
      }
      catch (Exception e)
      {
         LoggingError(10900,
               "Invalid Program File Encoding",
               "The defined Charset=" + m_sFileEncoding + "< is invalid. Reset to Charset=" + rcCharset.displayName() + "<!");
      }
      return rcCharset;
   }

   /** 
    * Get the log file name.
    * @return the complete log file path and name.
    */
   public String getLogFileName ()
   {
      return m_sErrorLogFileName;
   }

   /** 
    * Set the log file activity.
    * @param isActive - true to activate the file logging
    */
   public boolean setLogFileActive (boolean isActive)
   {
      if (true == isActive && m_bwLogfile == null)
      {
         LoggingWarning(10902,
               "No log file defined.",
               "Output to log file cannot be activated!");
         return false;
      }

      if (m_bwLogfile != null)
      {
         if (false == isActive)
         {
            LoggingInfo("Log file output disabled!");
            m_bwLogfileIsActive = isActive;
         }
      }
      if (m_bwLogfile != null)
      {
         if (true == isActive)
         {
            LoggingInfo("Log file output enabled!");
            m_bwLogfileIsActive = isActive;
         }
      }
      return m_bwLogfileIsActive;
   }

   /** 
    * Check, if logging in log file is active.
    * @return true, if active, else false.
    */
   public boolean isLogFileActive ()
   {
      return m_bwLogfileIsActive;
   }

   /** 
    * Return the last error code written.
    * @return the last error code.
    */
   public int getLastErrCode ()
   {
      return m_lastErrorCode;
   }

   /** 
    * Return the last error message written.
    * @return the last error message.
    */
   public String getLastErrMsg ()
   {
      return m_lastErrorMsg;
   }

   /** 
    * Return a string with the number of errors and warnings as result of parsing.
    * @return a string with summarized numbers of errors and warnings.
    */
   public String getResult ()
   {
      if (m_nbErrors + m_nbWarnings == 0)
      {
         return "[Info] Logging results: No errors or warnings detected.";
      }
      else if (m_nbErrors == 0)
      {
         return "[Warning] Logging results: " + m_nbWarnings + " warning" + ((m_nbWarnings > 1) ? "s" : "") + " detected!";
      }
      else
      {
         return "[Error] Logging results: " + m_nbErrors + " error" + ((m_nbErrors > 1) ? "s" : "") + " and " + m_nbWarnings + " warning" + ((m_nbWarnings > 1) ? "s" : "") + " detected!";         
      }
   }

   /** 
    * Generate a simple text message line.
    * @param sShortMsg is the short message text.
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingText (String sShortMsg)
   {
      int iSev = 0;
      int iMsgNb = 0;
      String[] sLongMsgArr = null;
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsgArr);
   }

   /** 
    * Generate a simple info message.
    * @param sShortMsg is the short message text.
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingInfo (String sShortMsg)
   {
      int iSev = 1;
      int iMsgNb = 0;
      String[] sLongMsgArr = null;
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsgArr);
   }

   /** 
    * Generate a warning with severity 3.
    * @param iMsgNb is the error number.
    * @param sShortMsg is the short message text.
    * @param sLongMsgArr is the long message text array.
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingWarning (int iMsgNb, String sShortMsg, String[] sLongMsgArr)
   {
      int iSev = 3;
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsgArr);
   }
   
   /** 
    * Generate a warning with severity 3.
    * @param iMsgNb is the error number.
    * @param sShortMsg is the short message text.
    * @param sLongMsg is the long message text (split on newline characters).
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingWarning (int iMsgNb, String sShortMsg, String sLongMsg)
   {
      int iSev = 3;
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsg);
   }
   
   /** 
    * Generate an Error with severity 4.
    * @param iMsgNb is the error number.
    * @param sShortMsg is the short message text.
    * @param sLongMsgArr is the long message text array.
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingError (int iMsgNb, String sShortMsg, String[] sLongMsgArr)
   {
      int iSev = 4;
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsgArr);
   }
   
   /** 
    * Generate an Error with severity 4.
    * @param iMsgNb is the error number.
    * @param sShortMsg is the short message text.
    * @param sLongMsg is the long message text (split on newline characters).
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingError (int iMsgNb, String sShortMsg, String sLongMsg)
   {
      int iSev = 4;
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsg);
   }
   
   /** 
    * Generate a Fatal Error with severity 5.
    * @param iMsgNb is the error number.
    * @param sShortMsg is the short message text.
    * @param sLongMsgArr is the long message text array.
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingAbend (int iMsgNb, String sShortMsg, String[] sLongMsgArr)
   {
      int iSev = 5;
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsgArr);
   }
   
   /** 
    * Generate a Fatal Error with severity 5.
    * @param iMsgNb is the error number.
    * @param sShortMsg is the short message text.
    * @param sLongMsg is the long message text (split on newline characters).
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingAbend (int iMsgNb, String sShortMsg, String sLongMsg)
   {
      int iSev = 5;
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsg);
   }
   
   /** 
    * Generate an Abend Message for java exceptions. Write detailed stack traces, if debug trace is active. 
    * @param iMsgNb is the error number.
    * @param ex is the exception.
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingExceptionAbend (int iMsgNb, Exception ex)
   {
      int iSev = 5;
      LoggingExceptionMessage (iSev, iMsgNb, ex);
   }

   /** 
    * Generate a Message for java exceptions. Write detailed stack traces, if debug trace is active. 
    * @param iSev is the severity level.
    * @param iMsgNb is the error number.
    * @param ex is the exception.
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingExceptionMessage (int iSev, int iMsgNb, Exception ex)
   {
      if (m_fatalError == true)
      {
         // we handled this already.. exit
         return;
      }

      String msgText = ex.getMessage();
      if (msgText == null)
      {
         msgText = "Logging exception (check CONSOLE output or set Trace=dbg for detailled stack trace)\n";
         if (isTraceFlagSet(TRACE_Debug) == false)
         {
            // if we don't get an error message and we don't have set Trace=dbg, we dump the trace now on the console
            ex.printStackTrace();
         }
      }

      if (msgText.startsWith("[Fatal Error]"))
      {
         // Runtime exception thrown in case of iSev=5
         LoggingWriteMessage(iSev, -1, msgText, "");
         // additional output to console
         if ((m_bwLogfileIsActive  && m_bwLogfile != null) && (m_bConsoleOutput == false))
         {
            System.out.println(msgText + "\n");
            System.out.flush();
         }
      }
      else
      {
         if (isTraceFlagSet(TRACE_Debug) == true)
         {
            // for debug, print message with full stack trace to console and log file
            ex.printStackTrace();
            Writer writer = new StringWriter();
            PrintWriter printWriter = new PrintWriter(writer);
            ex.printStackTrace(printWriter);
            LoggingWriteMessage(iSev, iMsgNb, msgText, writer.toString());
         }
         else
         {
            // no debug, write only message
            LoggingWriteMessage(iSev, iMsgNb, msgText, "");
         }
      }
   }

   /** 
    * Generate a message.
    * @param iSev is the severity level.
    * @param iMsgNb is the error number.
    * @param sShortMsg is the short message text.
    * @param sLongMsg is the long message text (split on newline characters).
    * @see UtilLogErr#LoggingWriteMessage(int, int, String, String [])
    */
   public void LoggingWriteMessage (int iSev, int iMsgNb, String sShortMsg, String sLongMsg)
   {
      String[] sLongMsgArr = null;
      if ((sLongMsg != null) && (sLongMsg.length() > 0))
      {
         sLongMsgArr = sLongMsg.split("[\\r\\n]+|[\\n]+");
      }
      LoggingWriteMessage (iSev, iMsgNb, sShortMsg, sLongMsgArr);
   }

   /** 
    * Generate a message and write it to the log file. If the log file handler is <CODE>null</CODE> or an
    * error occurred on writing, the message is redirected to the standard output.<P>
    * For user defined messages, message numbers 1..9999 can be used. Messages &lt;=0 are for internal use only.
    * @param iSev is the severity level.
    * @param iMsgNb is the error number.
    * @param sShortMsg is the short message text.
    * @param sLongMsgArr is the long message text array.
    * @throws RuntimeException for fatal errors.
    */
   public void LoggingWriteMessage (int iSev, int iMsgNb, String sShortMsg, String[] sLongMsgArr)
   {
      if (sShortMsg == null) sShortMsg = "";
      boolean forcedAbend = false;

      // add message type
      String headerLine = "";
      switch (iSev) {
         case 0:
            headerLine = "";
            break;
         case 1:
         case 2:
            headerLine = "[Info] ";
            break;
         case 3:
            headerLine = "[Warning] ";
            m_nbWarnings++;
            break;
         case 4:
            headerLine = "[Error] ";
            m_nbErrors++;
            break;
         default:
            forcedAbend = true;
            headerLine = "[Fatal Error] ";
            if ((m_lastErrorCode == 0) || (iMsgNb > 0)) m_lastErrorCode = iMsgNb;
            m_nbErrors++;
      }

      // add message classification
      if (iMsgNb > 9999)
      {
         switch (iMsgNb) {
            // ### common messages
            case 10100:
               headerLine += "Parsing error";
               break;
            case 10200:
               headerLine += "Input failture";
               break;
            case 10301:
               headerLine += "Info";
               break;
            case 10303:
               headerLine += "Warning";
               break;
            case 10500:
               headerLine += "Data inconsistency";
               break;

            case 10900:
               headerLine += "Command Execution Failed";
               break;
            case 10901:
               headerLine += "System IO exception";
               break;
            case 10902:
               headerLine += "File Not Found exception";
               break;
            case 10903:
               headerLine += "Open Webpage exception";
               break;
            case 10904:
               headerLine += "Show Error Dialog";
               break;
            case 10905:
               headerLine += "Reconnect Required";
               break;
            // ### internal messages
            case 10995:
               headerLine += "Not Supported";
               break;
            case 10996:
               headerLine += "GeoTools Error";
               break;
            case 10997:
               headerLine += "Internal Error";
               break;
            case 10998:
               headerLine += "Software Error";
               break;
            case 10999:
               // reserved for final try/catch exception, to ensure correct program ending on not handled Java system exceptions
               headerLine += "Java System exception";
               forcedAbend = false;
               break;
            default:
               //headerLine = "";
         }
         headerLine += " (rc=" + iMsgNb + "): " + sShortMsg;
      }
      else if (iMsgNb > 0)
      {
         // user defined local error messages 1..9999
         headerLine += ": " + sShortMsg;
      }

      // reserved for simple message text
      if (0 == iMsgNb) headerLine += sShortMsg;
 
      // write header line to log file or console
      StringBuffer traceLine = new StringBuffer(headerLine);
      if (sLongMsgArr != null)
      {
         for (int iCnt = 0; iCnt < sLongMsgArr.length; iCnt++)
         {
            traceLine.append("\n+\t");
            traceLine.append(sLongMsgArr[iCnt]);
            traceLine.append("\n");
         }
      }

      // write header [+long message] to log file or console
      writeLog (traceLine.toString());

      if ((forcedAbend == true) || (m_fatalError == true))
      {
         if (m_fatalError == false)
         {
            StringBuffer sLongMsg = new StringBuffer();
            for (String msg : sLongMsgArr)
            {
               sLongMsg.append(msg);
               sLongMsg.append("\n");
            }
            JModalDialog.showError(headerLine, sLongMsg.toString());
            m_fatalError = true;
            m_lastErrorMsg = headerLine;
            /*=====================================
             * Program exit
             *=====================================*/
            Starter.cleanupAndExit(true);
         }
      }
   }
   
   /** 
    * Generate a debug trace.<P>
    * The trace has the format:
    * <PRE>
    * [Trace::dbg] <text>
    * </PRE>
    * @param sText is the text to be written in the log file, if the trace flag includes the dbg option
    */
   public void TraceDebug (String sText)
   {
      if (isTraceFlagSet(TRACE_Debug) == true)
      {
         String traceLine = "[Trace::dbg] " + sText;

         // write message to log file or console
         writeLog (traceLine);
      }
   }

   /** 
    * Generate a command trace.<P>
    * The trace has the format:
    * <PRE>
    * [Trace::cmd] <text>
    * </PRE>
    * @param sText is the text to be written in the log file, if the trace flag includes the cmd option
    */
   public void TraceCmd (String sText)
   {
      if (isTraceFlagSet(TRACE_Cmd) == true)
      {
         String traceLine = "[Trace::cmd] " + sText;

         // write message to log file or console
         writeLog (traceLine);
      }
   }

   /** 
    * Generate a stdout trace.<P>
    * The trace has the format:
    * <PRE>
    * [Trace::out] <text>
    * </PRE>
    * @param sText is the text to be written in the log file, no trace flag
    */
   public void TraceOut (String sText)
   {
      String traceLine = "[Trace::out] " + sText;

      // write message to log file or console
      writeLog(traceLine);
   }

   /** 
    * Generate a stderr trace.<P>
    * The trace has the format:
    * <PRE>
    * [Trace::err] <text>
    * </PRE>
    * @param sText is the text to be written in the log file, no trace flag
    */
   public void TraceErr (String sText)
   {
      String traceLine = "[Trace::err] " + sText;

      // write message to log file or console
      writeLog(traceLine);
   }

   /** 
    * Generate a trace for initialization steps.<P>
    * The trace has the format:
    * <PRE>
    * [Trace::ini] <text>
    * </PRE>
    * @param sText is the text to be written in the log file, if the trace flag includes the ini option
    */
   public void TraceIni (String sText)
   {
      if (isTraceFlagSet(TRACE_Init) == true)
      {
         String traceLine = "[Trace::ini] " + sText;

         // write message to log file or console
         writeLog (traceLine);
      }
   }

   /**
    * Close the error log file.
    */
   public void close ()
   {
      if (m_bwLogfile != null)
      {
         try
         {
            // flush and close
            m_bwLogfile.flush();
            m_bwLogfile.close();
            m_bwLogfile = null;
            m_sErrorLogFileName = null;
            m_bwLogfileIsActive = false;
         }
         catch (IOException e)
         {
            // ...can be ignored.
         }
      }
   }

   // Utility: write to log file (or standard output)
   private void writeLog (String sText)
   {
      if (sText != null)
      {
         try
         {
            if (m_bwLogfileIsActive && m_bwLogfile != null)
            {
               // output to log file
               m_bwLogfile.write(sText + "\n");
               m_bwLogfile.flush();

               if (m_bConsoleOutput == true)
               {
                  // additional output to the console
                  System.out.println(formatToHtml(sText));
                  System.out.flush();
               }
            }
            else
            {
               if (m_bConsoleOutput == true)
               {
                  // output to the console
                  System.out.println(formatToHtml(sText));
                  System.out.flush();
               }
               else
               {
                  // output to stdout
                  System.out.println(sText);
                  System.out.flush();
               }
            }
         } // try
         catch (IOException e)
         {
            System.out.println(sText);
            System.out.flush();
         }
      }
   }

   /**
    * Format text for HTML console output
    * 
    * @param sText
    *           is the text to be formatted
    * @return the formatted text
    */
   private String formatToHtml(String sText)
   {
      String sPrefix = "";
      String sPostfix = "";
      int iStartMsg = 0;
      if (sText.startsWith("[Info]"))
      {
         iStartMsg = 7;
         sPrefix = "<p class=\"inf\">";
         sPostfix = "</p>";
      }
      else if (sText.startsWith("[Warning]"))
      {
         iStartMsg = 10;
         sPrefix = "<p class=\"er3\">";
         sPostfix = "</p>";
      }
      else if (sText.startsWith("[Error]"))
      {
         iStartMsg = 8;
         sPrefix = "<p class=\"er4\">";
         sPostfix = "</p>";         
      }
      else if (sText.startsWith("[Fatal Error]"))
      {
         iStartMsg = 14;
         sPrefix = "<p class=\"er5\">";
         sPostfix = "</p>";
      }
      else if (sText.startsWith("[Trace::out]"))
      {
         iStartMsg = 13;
         sPrefix = "<p class=\"out\">";
         sPostfix = "</p>";
      }
      else if (sText.startsWith("[Trace::err]"))
      {
         iStartMsg = 13;
         sPrefix = "<p class=\"err\">";
         sPostfix = "</p>";
      }
      else if (sText.startsWith("[Trace::ini]"))
      {
         iStartMsg = 13;
         sPrefix = "<p class=\"ini\">";
         sPostfix = "</p>";
      }
      else if (sText.startsWith("[Trace::cmd]"))
      {
         iStartMsg = 13;
         sPrefix = "<p class=\"cmd\">";
         sPostfix = "</p>";
      }
      else if (sText.startsWith("[Trace::dbg]"))
      {
         iStartMsg = 13;
         sPrefix = "<p class=\"dbg\">";
         sPostfix = "</p>";
      }
      else  // direct stdout/stderr output
      {
         sPrefix = "<p class=\"ext\">";
         sPostfix = "</p>";
      }

      // the used JEditorPane to display the output seems to support only 'normal' ASCII signs and transforms 'higher' - like '<' - ASCII codes in &xx; :( 
//      sText = sText.replace("<", "&lt;");
//      sText = sText.replace(">", "&gt;");
//      sText = sText.replace("\"", "&quot;");
//      sText = sText.replace("&", "&amp;");
      sText = sText.replace("\n$", "");
      sText = sText.replace("\n", "<br>");

      return sPrefix + sText.substring(iStartMsg) + sPostfix;
   }

   /**
    * Activate/Deactivate Console output<p>
    * The Console is a separate GUI process that interprocess communicate through named piles (redirected stdout/stderr).
    * 
    * @param mode
    *           if <code>true</code>, output to console will be activated - else, output to console will be deactivated.
    */
   public static void setConsoleOutput(boolean mode)
   {
      m_bConsoleOutput = mode;
   }

   /**
    * Set the application start time manually.
    * 
    * @return the current time in milliseconds
    */
   public long setAppStartTime()
   {
      m_appStartTime = System.currentTimeMillis();
      return m_appStartTime;
   }

   /**
    * Get the application elapsed time and generate a debug trace output.
    * 
    * @return the application elapsed time in milliseconds
    */
   public long getAppElapsedTime()
   {
      long stopTime = System.currentTimeMillis();
      long deltaTime = stopTime - m_appStartTime;
      TraceDebug("Application elapsed time: " + StringFormat.long2String(deltaTime, "") + "ms");
      return deltaTime;
   }

   /**
    * Set the current start time for elapsed time measurements.
    * 
    * @return the current time in milliseconds
    */
   public long setCurStartTime()
   {
      m_curStartTime = System.currentTimeMillis();
      return m_curStartTime;
   }

   /**
    * Get the elapsed time until the last call of set/get current time and generate a debug trace output.
    * 
    * @param msg
    *           is a message for the debug output.
    * @return the delta time between last calls for current time.
    */
   public long getCurElapsedTime(String msg)
   {
      long stopTime = System.currentTimeMillis();
      long deltaTime = stopTime - m_curStartTime;
      TraceDebug("Delta elapsed time [" + msg + "]: " + StringFormat.long2String(deltaTime, "") + "ms");
      setCurStartTime();
      return deltaTime;
   }
}
