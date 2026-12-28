package android.media;

import android.os.RemoteException;

public interface IVolumeController extends android.os.IInterface {
    void displaySafeVolumeWarning(int flags) throws RemoteException;
    void volumeChanged(int streamType, int flags) throws RemoteException;
    void masterMuteChanged(int flags) throws RemoteException;
    void setLayoutDirection(int layoutDirection) throws RemoteException;
    void dismiss() throws RemoteException;
    void setA11yMode(int mode) throws RemoteException;

    abstract class Stub extends android.os.Binder implements IVolumeController {
        public android.os.IBinder asBinder() {
            return this;
        }
    }
}
