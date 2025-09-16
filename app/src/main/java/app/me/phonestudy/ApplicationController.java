package app.me.phonestudy;

import android.app.Application;
import android.util.Log;

import de.lmu.ifi.researchime.contentabstraction.RIMEInputContentProcessingController;
import de.lmu.ifi.researchime.contentextraction.DbInitializer;


/**
 * Overrides the base' ApplicationController, to do stuff that is not possible from within the base' ApplicationController
 */
public class ApplicationController extends Application {

    public static final String TAG = "ApplicationController";
    protected static ApplicationController sInstance;


    @Override
    public void onCreate() {
        // initialize the singleton
        sInstance = this;

        // initialize the 2 ResearchIME module databases
        // TODO this is module related stuff that must happen at app init
        RIMEInputContentProcessingController.initDatabase(getApplicationContext());
        DbInitializer.initRimeContentExtractionDb(getApplicationContext());
        Log.i(TAG,"initialized the two ResearchIME module databases");

        super.onCreate();
    }


    public static synchronized ApplicationController getInstance() {
        return sInstance;
    }


}
