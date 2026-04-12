package br.com.suaempresa.grafica.infrastructure.config;

import java.util.Arrays;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class DatabaseMigrationConfiguration {

  @Bean(initMethod = "migrate")
  Flyway flyway(DataSource dataSource) {
    return Flyway.configure().dataSource(dataSource).locations("classpath:db/migration").load();
  }

  @Bean
  static BeanFactoryPostProcessor entityManagerFactoryDependsOnFlyway() {
    return beanFactory -> {
      if (!beanFactory.containsBeanDefinition("entityManagerFactory")) {
        return;
      }

      var entityManagerFactory = beanFactory.getBeanDefinition("entityManagerFactory");
      entityManagerFactory.setDependsOn(appendDependency(entityManagerFactory, "flyway"));
    };
  }

  private static String[] appendDependency(BeanDefinition beanDefinition, String dependency) {
    var dependencies = beanDefinition.getDependsOn();

    if (dependencies == null) {
      return new String[] {dependency};
    }

    if (Arrays.asList(dependencies).contains(dependency)) {
      return dependencies;
    }

    var updatedDependencies = Arrays.copyOf(dependencies, dependencies.length + 1);
    updatedDependencies[dependencies.length] = dependency;
    return updatedDependencies;
  }
}
