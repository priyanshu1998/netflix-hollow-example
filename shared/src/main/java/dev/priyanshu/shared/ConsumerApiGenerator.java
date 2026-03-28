package dev.priyanshu.shared;

import com.netflix.hollow.api.codegen.HollowAPIGenerator;
import com.netflix.hollow.core.write.HollowWriteStateEngine;
import com.netflix.hollow.core.write.objectmapper.HollowObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


public class ConsumerApiGenerator {
    private static final Logger logger = LoggerFactory.getLogger(ConsumerApiGenerator.class);


    public static void main(String[] args) {
        if (args.length == 0 || args[0] == null || args[0].trim().isEmpty()) {
            logger.error("Missing required argument: <output-directory>. Usage: java dev.priyanshu.shared.ConsumerApiGenerator <output-directory>");
            throw new IllegalArgumentException("Output directory argument is required.");
        }
        String sourceDir = args[0];
        Path outputPath = getGeneratedSourceDirectory(sourceDir);

        HollowWriteStateEngine writeEngine = new HollowWriteStateEngine();
        HollowObjectMapper mapper = new HollowObjectMapper(writeEngine);

        mapper.initializeTypeState(MonitoringEvent.class);

        logger.info("Starting HollowAPIGenerator with destination: {}", outputPath);

        HollowAPIGenerator generator = new HollowAPIGenerator.Builder()
                .withDestination(outputPath)
                .withAPIClassname("MonitoringEventAPI")
                .withPackageName("dev.priyanshu.shared.consumer.api")
                .withDataModel(writeEngine)
                .build();
        try {
            generator.generateSourceFiles();
        } catch (IOException e) {
            logger.error("Error generating consumer API source files", e);
            throw new RuntimeException(e);
        }
    }

    private static Path getGeneratedSourceDirectory(String sourceDir) {
        Path generatedSourceDir = Paths.get(sourceDir);
        try {
            Files.createDirectories(generatedSourceDir);
        } catch (IOException e) {
            logger.error("Unable to create output directory {}", generatedSourceDir, e);
            throw new RuntimeException(e);
        }

        return generatedSourceDir;
    }
}
