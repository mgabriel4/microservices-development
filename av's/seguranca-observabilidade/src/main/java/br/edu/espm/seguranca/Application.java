package br.edu.espm.seguranca;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
@SpringBootApplication
@OpenAPIDefinition(info=@Info(title="MS-AV-02 - Segurança e Observabilidade",version="1.0",description="API REST para usuários, controle de tentativas e monitoramento"))
public class Application {
 public static void main(String[] args){SpringApplication.run(Application.class,args);}
}
