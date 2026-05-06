package org.halkKatilim.selector;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import org.halkKatilim.constant.ElementInfo;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.halkKatilim.selector.SelectorText.*;

public enum ElementRegistry {
    INSTANCE;
    private final Logger log = LoggerFactory.getLogger(ElementRegistry.class);
    ConcurrentMap<String, Object> elementMapList;

    ElementRegistry() {
        String currentWorkingDir = System.getProperty("user.dir");
        String directoryName = currentWorkingDir + "/src/test/resources/elements";
        initMap(getFileList(directoryName));
    }

    public void initMap(List<File> fileList) {
        elementMapList = new ConcurrentHashMap<>();
        Gson gson = new Gson();
        Type elementType = new TypeToken<List<ElementInfo>>() {}.getType();
        
        log.info(FILES_FOUND, fileList.size());
        
        fileList.parallelStream().forEach(file -> {
            log.debug(LOADING_FILE, file.getName());
            try (Reader reader = new FileReader(file)) {
                List<ElementInfo> elements = gson.fromJson(reader, elementType);
                if (elements == null) return;
                
                log.debug(LOADED_ELEMENTS, elements.size(), file.getName());
                
                for (ElementInfo el : elements) {
                    if (el.getKey() != null) {
                        elementMapList.put(el.getKey(), el);
                    }
                }
            } catch (JsonSyntaxException | IOException e) {
                log.error(JSON_PARSE_ERROR, file.getPath(), e.getMessage());
                throw new RuntimeException(e);
            }
        });
        
        log.info(REGISTRY_INITIALIZED, elementMapList.size());
    }

    private List<File> getFileList(String directoryName) {
        try (Stream<Path> paths = Files.walk(Paths.get(directoryName))) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json"))
                    .map(Path::toFile)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            log.error(FILE_WALK_ERROR, directoryName, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public ElementInfo findElementInfoByKey(String key) {
        ElementInfo info = (ElementInfo) elementMapList.get(key);
        if (info == null) {
            log.warn(ELEMENT_INFO_NOT_FOUND, key);
        }
        return info;
    }
}