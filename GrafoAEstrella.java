package Metrorrey;

import org.jgrapht.graph.DefaultUndirectedWeightedGraph;

public class GrafoAEstrella extends DefaultUndirectedWeightedGraph<Estacion, AristaAEstrella>{
    
    public GrafoAEstrella(){
        super(AristaAEstrella.class);
    }

    public void conectarVertices(Estacion origen, Estacion destino,  double heuristica, double paramreal){
        if(!this.containsVertex(origen))
        this.addVertex(origen);
        if(!this.containsVertex(destino))
        this.addVertex(destino);

        AristaAEstrella arista = new AristaAEstrella(heuristica);

        this.addEdge(origen, destino, arista);

        this.setEdgeWeight(arista, paramreal);
    }

    public double getHeuristica(Estacion origen, Estacion destino){
        AristaAEstrella arista = this.getEdge(origen, destino);
        if(arista == null) {
            throw new IllegalArgumentException("No existe la conexión");
        }
        else{
            return arista.getHeuristica();
        }
    }
    
    public double getParamReal(Estacion origen, Estacion destino){
        AristaAEstrella arista = this.getEdge(origen, destino);
        return this.getEdgeWeight(arista);
    }
}
