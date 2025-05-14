package utils;

import gnu.io.CommPort;
import gnu.io.CommPortIdentifier;
import gnu.io.SerialPort;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Enumeration;

public class ArduinoManager {
    private SerialPort serialPort;
    private OutputStream outputStream;
    private InputStream inputStream;
    private boolean connected = false;
    private String portName;

    public ArduinoManager() {
    }

    public ArrayList<String> getAvailablePorts() {
        ArrayList<String> ports = new ArrayList<>();
        Enumeration<?> portEnum = CommPortIdentifier.getPortIdentifiers();
        while (portEnum.hasMoreElements()) {
            CommPortIdentifier portIdentifier = (CommPortIdentifier) portEnum.nextElement();
            ports.add(portIdentifier.getName());
        }
        return ports;
    }

    public boolean connect(String portName) {
        this.portName = portName;
        try {
            CommPortIdentifier portIdentifier = CommPortIdentifier.getPortIdentifier(portName);
            if (portIdentifier.isCurrentlyOwned()) {
                System.err.println("Port already in use");
                return false;
            }

            CommPort commPort = portIdentifier.open(this.getClass().getName(), 2000);
            if (commPort instanceof SerialPort) {
                serialPort = (SerialPort) commPort;
                serialPort.setSerialPortParams(9600, SerialPort.DATABITS_8, SerialPort.STOPBITS_1, SerialPort.PARITY_NONE);

                outputStream = serialPort.getOutputStream();
                inputStream = serialPort.getInputStream();

                connected = true;
                return true;
            } else {
                System.err.println("Not a serial port");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void disconnect() {
        try {
            if (outputStream != null) outputStream.close();
            if (inputStream != null) inputStream.close();
            if (serialPort != null) serialPort.close();
            connected = false;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public void sendAlert() {
        if (!connected) return;

        try {
            String message = "ALERTE_OFFRE_EXPIREE\n";
            outputStream.write(message.getBytes());
            outputStream.flush();

            // Attendre la réponse de l'Arduino
            byte[] buffer = new byte[1024];
            int len = -1;
            long startTime = System.currentTimeMillis();

            while ((len = inputStream.read(buffer)) == -1 &&
                    (System.currentTimeMillis() - startTime) < 3000) {
                Thread.sleep(100);
            }

            if (len != -1) {
                String response = new String(buffer, 0, len).trim();
                if (response.equals("ALERTE_RECUE")) {
                    System.out.println("Arduino a reçu l'alerte");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            disconnect();
        }
    }
}