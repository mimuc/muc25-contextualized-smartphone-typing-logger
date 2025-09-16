package app.me.phonestudy.logging.keyboard;


import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

import com.raizlabs.android.dbflow.sql.language.SQLite;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import de.lmu.ifi.researchime.contentabstraction.RIMECallback;
import de.lmu.ifi.researchime.contentabstraction.RIMEInputContentProcessingController;
import de.lmu.ifi.researchime.contentabstraction.model.InputContent;
import de.lmu.ifi.researchime.contentabstraction.model.MessageStatistics;
import de.lmu.ifi.researchime.contentabstraction.model.abstractedcontent.AbstractedAction;
import de.lmu.ifi.researchime.contentabstraction.model.abstractedcontent.WordFrequency;
import de.lmu.ifi.researchime.contentabstraction.model.config.RIMEContentAbstractionConfig;
import de.lmu.ifi.researchime.contentextraction.FullMessageWordExtractor;
import de.lmu.ifi.researchime.contentextraction.KeyboardMessageStatisticsGenerator;
import de.lmu.ifi.researchime.contentextraction.MessageDiffWordEventExtractor;
import de.lmu.ifi.researchime.contentextraction.logging.InputLogger;
import de.lmu.ifi.researchime.contentextraction.model.AbstractActionEventJson;
import de.lmu.ifi.researchime.contentextraction.model.MessageStatisticsJson;
import de.lmu.ifi.researchime.contentextraction.model.WordFrequencyJson;
import de.lmu.ifi.researchime.contentextraction.model.event.ContentChangeEvent;
import de.lmu.ifi.researchime.contentextraction.model.event.Event;

public class PhoneStudyKeyboardAccessibilityService extends AccessibilityService {

    private static final String TAG = "PhoneStudyKeyboardAccessibilityService";

    // other services
    private final MessageDiffWordEventExtractor messageDiffWordEventExtractor;
    private final FullMessageWordExtractor fullMessageWordExtractor;
    private final KeyboardMessageStatisticsGenerator keyboardMessageStatisticsGenerator;

    // data //TODO public only for testing
    public List<Event> keyboardEvents;
    public String initialContent;
    private String cachedHintText = null;

    public PhoneStudyKeyboardAccessibilityService() {
        Log.i(TAG,"constructor call");
        keyboardEvents = new ArrayList<>();

        messageDiffWordEventExtractor = new MessageDiffWordEventExtractor();
        fullMessageWordExtractor = new FullMessageWordExtractor();
        keyboardMessageStatisticsGenerator = new KeyboardMessageStatisticsGenerator();
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.i(TAG,"onServiceConnected()");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
       
            try {
                Log.i(TAG,AccessibilityEvent.eventTypeToString(event.getEventType()) + " | " + event.getPackageName() + " | " + event.getContentDescription() + " | " + event.getText());

                if (AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED == event.getEventType() && !event.isPassword()) {
                    Log.i(TAG, "TYPE_VIEW_TEXT_CHANGED, packageName: " + event.getPackageName() + ", textBefore: " + event.getBeforeText() + ", text: " + event.getText());

                    // create ContentChangeEvents
                    Event contentChangeEvent = new ContentChangeEvent(event.getText().get(0).toString(), null);
                    // ---- hint text ----
                    // first: try to get hint text property

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && event.getSource() != null && event.getSource().getHintText() != null) {
                        contentChangeEvent.setFieldHintText(event.getSource().getHintText().toString());
                        Log.i(TAG,"used hintText property: "+event.getSource().getHintText().toString());
                    }
                    else if (cachedHintText != null) {
                        // if that doesnt work, use the previous text if there is one cached
                        // TODO using cached hint text is disabeld, as it may sometimes log user content
    //                    contentChangeEvent.setFieldHintText(cachedHintText);
    //                    Log.i(TAG,"used cached hint text: "+cachedHintText);
                    }

                    try {
                        contentChangeEvent.setFieldPackageName(event.getPackageName().toString());
                    } catch (Exception e) {
                        Log.i(TAG, "Could not fetch packageName of event source node", e);
                    }

                    keyboardEvents.add(contentChangeEvent);
                    if (keyboardEvents.size() == 1) {
                        if (event.getBeforeText() != null) {
                            initialContent = event.getBeforeText().toString();
                        } else {
                            initialContent = "";
                        }
                    }
                }

                // entering a new node -> cache the hint text, in case this is a textfield
                if (AccessibilityEvent.TYPE_VIEW_FOCUSED == event.getEventType() && keyboardEvents.size() == 0) {
                    try {
                        cachedHintText = event.getText().get(0).toString();
                        Log.i(TAG, "caching hint text: " + cachedHintText);
                    } catch (Exception e) {
                        Log.w(TAG, "could not fetch hint text from event: " + event.toString(), e);
                    }
                }
                // leaving a textfield
                if (AccessibilityEvent.TYPE_VIEW_FOCUSED == event.getEventType() && keyboardEvents.size() > 0) {
                    Log.i(TAG, "keyboard session ended");
                    onFinishInput();
                }
            } catch(Exception e){
                Log.w(TAG, "exception in onAccessibilityEvent() for event " + (event != null ? event.toString() : ""), e);
            }
    }

    public void onFinishInput(){ //TODO public only for testing
        if (keyboardEvents.size() < 1){
            return;
        }
        // take current events, and decouple this list from the actively used for collecting new events
        final List<Event> currentKeyboardEvents = keyboardEvents;
        final String currentInitialContent = initialContent;
        keyboardEvents = new ArrayList<>();
        initialContent = null;
        cachedHintText = null;



        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(new Runnable() {
            @Override
            public void run() {
               researchImePreprocessing(getApplicationContext(), currentKeyboardEvents, currentInitialContent);
            }
        });
    }

    /**
     * Does all the preprpcessing steps (transforming AccessibilityEvents to High Level Content Change events etc)
     * that are in the keyboard app done by the ContentAbstractionCaller class
     * @param contentChangeEvents
     */
    private void researchImePreprocessing(final Context context, List<Event> contentChangeEvents, String initialContent){
        Log.i(TAG,"researchImePreprocessing()");
        final String username = "testuser"; // TODO implement a username here

        // ----- create a "message-object" (class InputContent) -----
        // it is used to know which events belong together, and holds message statistics
        InputContent inputContent = new InputContent();
        inputContent.save();

        // -------- generate message statistics --------
        MessageStatistics messageStatistics = keyboardMessageStatisticsGenerator.createMessageStatistics(contentChangeEvents);
        inputContent.setMessageStatistics(messageStatistics);
        try {
            // save into db, which is a different one than the content extraction module (database exists per module)
            MessageStatisticsJson.fromMessageStatistics(messageStatistics, username).save();
        } catch (Exception e){
            Log.e(TAG,"saving MessageStatistics from content_abstraction module failed",e);
        }

        // ----- create ContentChange events for message diff ------
        // each word the user adds, edits or removes yields one event.
        // Words that existed in the input field before and were not changed are not regarded
        List<de.lmu.ifi.researchime.contentabstraction.model.rawcontent.ContentChangeEvent> highLevelEvents = messageDiffWordEventExtractor.extractHigherLevelContentChangeEvents(inputContent, contentChangeEvents, initialContent);
        inputContent.setContentChangeEvents(highLevelEvents);
        InputLogger.log(context, contentChangeEvents, highLevelEvents);
        for(de.lmu.ifi.researchime.contentabstraction.model.rawcontent.ContentChangeEvent contentChangeEvent : highLevelEvents){
            Log.i(TAG,contentChangeEvent.toString());
            contentChangeEvent.save();
        }
        Log.i(TAG,"message diff: "+highLevelEvents.size()+" high level events extracted and saved.");

//        // ----- create ContentChange events for full message ------
//        // a CONTAINED event is created for each word of the message
//        // no matter whether it was in the textfield before, or added during that typing session
//        List<de.lmu.ifi.researchime.contentabstraction.model.rawcontent.ContentChangeEvent> highLevelEventsFullMsg = fullMessageWordExtractor.extractHigherLevelContentChangeEvents(inputContent, contentChangeEvents, initialContent);
//        inputContent.getContentChangeEvents().addAll(highLevelEventsFullMsg);
//        InputLogger.log(context, contentChangeEvents, highLevelEventsFullMsg);
//        for(de.lmu.ifi.researchime.contentabstraction.model.rawcontent.ContentChangeEvent contentChangeEvent : highLevelEventsFullMsg){
//            contentChangeEvent.save();
//        }
//        Log.i(TAG,"full message: "+highLevelEvents.size()+" high level events extracted an saved.");

        // ----- call content abstraction module -----
        RIMEContentAbstractionConfig rimeContentAbstractionConfig = SQLite.select().from(RIMEContentAbstractionConfig.class).querySingle();
        if (rimeContentAbstractionConfig != null) {
            RIMEInputContentProcessingController rimeInputContentProcessingController = new RIMEInputContentProcessingController(context, rimeContentAbstractionConfig);
            rimeInputContentProcessingController.processContentChangeEvents(context, highLevelEvents, new RIMECallback() {
                @Override
                public boolean onAbstractedActionEventsReady(List<AbstractedAction> abstractedActionEvents) {
                    Log.d(TAG,"onAbstractedActionEventsReady()");
                    try {
                        // save into db, which is a different one than the content extraction module (database exists per module)
                        for (AbstractedAction abstractedAction : abstractedActionEvents) {
                            AbstractActionEventJson.fromAbstractActionEvent(abstractedAction, username).save();
                        }
                        // TODO transaction to revert the already done events in case of failure
                    } catch (Exception e){
                        Log.e(TAG,"saving AbstractAction events from content_abstraction module failed",e);
                        return false;
                    }

                    return true;
                }

                @Override
                public boolean onWordFrequenciesChanged(List<WordFrequency> wordFrequencies) {
                    Log.d(TAG,"onWordFrequenciesChanged()");
                    try {
                        // save into db, which is a different one than the content extraction module (database exists per module)
                        for (WordFrequency wordFrequency : wordFrequencies) {
                            WordFrequencyJson.fromWordFrequency(wordFrequency, username).save();
                        }
                    } catch (Exception e){
                        Log.e(TAG,"saving WordFrequency counts from content_abstraction module failed",e);
                        return false;
                    }

                    return true;
                }
            });

            // clean up old HighLevelContentChangeEvents (not those of this processing; due to asynchronous execution)
            rimeInputContentProcessingController.cleanupOldHLCCEs(context, rimeContentAbstractionConfig);
        }
        else {
            Log.w(TAG,"Will not trigger event extraction, because no RIMEContentAbstractionConfig was found");
        }
    }

    private List<String> getKeyboardAppPackages(){
        InputMethodManager imeManager = (InputMethodManager) getApplicationContext().getSystemService(INPUT_METHOD_SERVICE);
        List<String> packageNames = new ArrayList<>();
        for (InputMethodInfo imei : imeManager.getEnabledInputMethodList()){
            packageNames.add(imei.getPackageName());
        }
        return packageNames;
    }

    @Override
    public void onInterrupt() {

    }
}



