package com.enterprise.ai.workspace.service;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import com.enterprise.ai.workspace.rag.service.RagService;
@Service public class VectorService {
 @Value("${qdrant.url}") String url; @Value("${qdrant.key}") String key;
 private final RagService rag; public VectorService(RagService rag){this.rag=rag;}
 public boolean enabled(){return !url.isBlank();}
 private RestClient client(){var b=RestClient.builder().baseUrl(url);if(!key.isBlank())b.defaultHeader("api-key",key);return b.build();}
 public synchronized void index(String id,String workspace,String text){if(!enabled())return;var v=rag.embed(text);var c=client();try{c.get().uri("/collections/knowledge_workspace").retrieve().toBodilessEntity();}catch(org.springframework.web.client.HttpClientErrorException.NotFound e){c.put().uri("/collections/knowledge_workspace").body(Map.of("vectors",Map.of("size",v.size(),"distance","Cosine"))).retrieve().toBodilessEntity();}c.put().uri("/collections/knowledge_workspace/points?wait=true").body(Map.of("points",List.of(Map.of("id",id,"vector",v,"payload",Map.of("workspaceId",workspace))))).retrieve().toBodilessEntity();}
 public Map<String,Double> search(String q,String workspace,int limit){var body=new HashMap<String,Object>();body.put("vector",rag.embed(q));body.put("limit",limit);if(workspace!=null&&!workspace.equals("ALL"))body.put("filter",Map.of("must",List.of(Map.of("key","workspaceId","match",Map.of("value",workspace)))));Map r=client().post().uri("/collections/knowledge_workspace/points/search").body(body).retrieve().body(Map.class);var out=new HashMap<String,Double>();for(Object o:(List)r.get("result")){Map m=(Map)o;out.put(m.get("id").toString(),((Number)m.get("score")).doubleValue());}return out;}
 public void delete(List<String> ids){if(enabled()&&!ids.isEmpty())client().post().uri("/collections/knowledge_workspace/points/delete?wait=true").body(Map.of("points",ids)).retrieve().toBodilessEntity();}
}