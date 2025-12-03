package org.example.analyzer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.example.model.ClassInfo;
import org.example.visitor.ClassInfoCollector;
import org.objectweb.asm.ClassReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JarAnalyzer {
    private static final Logger LOGGER = LoggerFactory.getLogger(JarAnalyzer.class);

    private static final String CLASS_EXTENSION = ".class";
    private static final Set<String> META_CLASS_NAMES = Set.of("module-info.class", "package-info.class");

    public Map<String, ClassInfo> getJarClassInfo(Path jarPath) throws IOException {
        Map<String, ClassInfo> classes = new HashMap<>();

        try (JarFile jarFile = new JarFile(jarPath.toFile())) {
            var entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();

                if (!entryName.endsWith(CLASS_EXTENSION)) {
                    continue;
                }

                if (META_CLASS_NAMES.stream().anyMatch(entryName::endsWith)) {
                    continue;
                }

                try (InputStream inputStream = jarFile.getInputStream(entry)) {
                    ClassInfo classInfo = analyzeClass(inputStream);
                    classes.put(classInfo.name(), classInfo);
                } catch (Exception e) {
                    LOGGER.error("Error while analyzing class {}: {}", entryName, e.getMessage(), e);
                }
            }
        }

        return classes;
    }

    private ClassInfo analyzeClass(InputStream classInputStream) throws IOException {
        ClassReader classReader = new ClassReader(classInputStream);
        ClassInfoCollector collector = new ClassInfoCollector();
        classReader.accept(collector, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return collector.getResult();
    }
}

