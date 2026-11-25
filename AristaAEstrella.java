package Metrorrey;
import org.jgrapht.graph.DefaultWeightedEdge;

public class AristaAEstrella extends DefaultWeightedEdge{

    private final double heuristica;

    public AristaAEstrella(double heuristica){
        this.heuristica = heuristica;
    }

    protected double getHeuristica(){
        return this.heuristica;
    }

    protected double getParamReal(){
        return super.getWeight();
    }
}
