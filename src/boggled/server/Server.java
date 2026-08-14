package boggled.server;

import boggled.server.app.ServerApp;
import boggled.server.app.ServerAppHelper;
import boggled.server.views.ServerMainView;
import org.omg.CORBA.ORB;
import org.omg.CORBA.ORBPackage.InvalidName;
import org.omg.CosNaming.NameComponent;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.CosNaming.NamingContextPackage.CannotProceed;
import org.omg.CosNaming.NamingContextPackage.NotFound;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;
import org.omg.PortableServer.POAManagerPackage.AdapterInactive;
import org.omg.PortableServer.POAPackage.ServantNotActive;
import org.omg.PortableServer.POAPackage.WrongPolicy;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Server {
	 private static ORB orb;
	 private static POA rootpoa;
	 private static NamingContextExt ncRef;
	 private static String name = "Boggled";
	 private static boolean isServerRunning = false;

	 public static void main (String[] args) {
		  new ServerMainView();
	 }

	 private static List<ServerShutdownListener> shutdownListeners = new ArrayList<>();

	 public static void addServerShutdownListener (ServerShutdownListener listener) {
		  shutdownListeners.add(listener);
	 }

	 public static void startServer ( ) {
		  if ( isServerRunning ) {
				JOptionPane.showMessageDialog(null,
														"Server is already running.",
														"Warning", JOptionPane.WARNING_MESSAGE);
				return;
		  }

		  isServerRunning = true;

		  new Thread(() -> {
				try {
					 orb = ORB.init(new String[]{}, null);

					 rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
					 rootpoa.the_POAManager().activate();

					 ServerImplementation servant = new ServerImplementation();
					 org.omg.CORBA.Object ref = rootpoa.servant_to_reference(servant);

					 ServerApp href = ServerAppHelper.narrow(ref);
					 org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
					 ncRef = NamingContextExtHelper.narrow(objRef);

					 NameComponent path[] = ncRef.to_name(name);
					 ncRef.rebind(path, href);

					 System.out.println("Server is running...");

					 orb.run();
				} catch (WrongPolicy | InvalidName | AdapterInactive | ServantNotActive | CannotProceed | NotFound |
							org.omg.CosNaming.NamingContextPackage.InvalidName e) {
					 throw new RuntimeException(e);
				}
		  }).start();
	 }

	 public static void shutdownServer ( ) {
		  if (!isServerRunning) {
				JOptionPane.showMessageDialog(null,
														"Server is not running. Please start the server first.",
														"Error", JOptionPane.ERROR_MESSAGE);
				return;
		  }

		  isServerRunning = false;

		  try {
				// Deactivate the POA manager
				rootpoa.the_POAManager().deactivate(true, true);

				// Unbind the server object from the naming service
				NameComponent[] path = ncRef.to_name(name);
				ncRef.unbind(path);

				// Shutdown the ORB
				orb.shutdown(true);
				JOptionPane.showMessageDialog(null,
														"Server is closed.",
														"Error", JOptionPane.ERROR_MESSAGE);

				// Notify shutdown listeners
				for (ServerShutdownListener listener : shutdownListeners) {
					 listener.onServerShutdown();
				}
		  } catch (Exception e) {
				JOptionPane.showMessageDialog(null,
														"Error shutting down server: " + e.getMessage(),
														"Error",
														JOptionPane.ERROR_MESSAGE);
		  }
	 }

	 public interface ServerShutdownListener {
		  void onServerShutdown ( );
	 }
}

