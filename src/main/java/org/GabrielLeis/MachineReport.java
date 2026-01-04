package org.GabrielLeis;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "report")
public class MachineReport {
    private String machineId;
    private Double temperature;
    private String status;

    public MachineReport() {}

    @XmlElement
    public void setMachineId(String machineId){ this.machineId = machineId; }
    public String getMachineId(){ return machineId; }

    @XmlElement
    public void setTemperature(Double temperature){ this.temperature = temperature; }
    public Double getTemperature() { return temperature; }

    @XmlElement
    public void setStatus(String status){ this.status = status; }
    public String getStatus(){ return status; }

    @Override
    public String toString(){
        return "Report [ID=" + machineId + ", Temp=" + temperature + "]";
    }
}
