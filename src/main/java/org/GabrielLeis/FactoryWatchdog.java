package org.GabrielLeis;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import java.io.File;
import java.nio.file.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class FactoryWatchdog {
    public static void main(String[] args) throws Exception {
        //Crear directorios relativos a la carpeta del proyecto
        Path incomDir = Paths.get("./incoming_reports");
        Path processedDir = Paths.get("./processed_reports");
        Files.createDirectories(incomDir);
        Files.createDirectories(processedDir);

        //Inicializamos la base de datos
        DatabaseHandler db  = new DatabaseHandler();
        db.initDB();

        //Preparar parser de XML
        JAXBContext context = JAXBContext.newInstance(MachineReport.class);

        //Revisamos activamente el directorio por cambios
        WatchService watcher = FileSystems.getDefault().newWatchService();
        incomDir.register(watcher,StandardWatchEventKinds.ENTRY_CREATE);

        //Para procesar archivos en múltiples hilos
        ExecutorService executor = Executors.newFixedThreadPool(3);

        System.out.println("Revisando por archivos XML en: " + incomDir.toAbsolutePath());
        System.out.println("--------------------------------------------------");

        while(true){
            WatchKey key;
            try{
                key = watcher.take();
            } catch (InterruptedException e){
                return;
            }

            for(WatchEvent<?> event: key.pollEvents()){
                Path fileName = (Path)event.context();
                System.out.println("Nuevo archivo detectado: " + fileName);

                executor.submit(() -> {
                    try {
                        //Esperamos a que el archivo este completamente escrito por el OS
                        Thread.sleep(500);

                        File xmlFile = incomDir.resolve(fileName).toFile();

                        if(!xmlFile.exists()) return;

                        System.out.println("Procesando " + fileName + " en hilo " + Thread.currentThread().getName());

                        //Leer XML
                        Unmarshaller unmarshaller = context.createUnmarshaller();
                        MachineReport report = (MachineReport) unmarshaller.unmarshal(xmlFile);

                        //Insertar en la base de datos
                        db.insertReport(report);

                        //Mover a directorio de procesados
                        Path destination  = processedDir.resolve(fileName);
                        Files.move(xmlFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
                        System.out.println("Archivo movido a carpeta de reportes procesados.\n");

                    } catch (Exception e){
                        System.err.println("Error en el hilo: " + Thread.currentThread().getName() + ": " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            }
            key.reset();
        }
    }
}