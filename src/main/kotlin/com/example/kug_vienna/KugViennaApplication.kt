package com.example.kug_vienna

import io.konform.validation.Validation
import io.konform.validation.constraints.maxLength
import io.konform.validation.constraints.minLength
import org.springframework.beans.factory.BeanRegistrarDsl
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Import
import org.springframework.web.servlet.function.body
import org.springframework.web.servlet.function.router
import tech.mappie.api.ObjectMappie

@SpringBootApplication
@Import(Registrar::class)
class KugViennaApplication

fun main(args: Array<String>) {
    val applicationContext = runApplication<KugViennaApplication>(*args)
}

class Registrar : BeanRegistrarDsl({
    registerBean<PeronService>(::PersonServiceImpl)
    registerBean {
        val personService = bean<PeronService>()
        OtherService(personService)
    }
    registerBean<GreetingService>()
    registerBean {
        router {
            val greetingService = bean<GreetingService>()
            GET("/hello") {
                ok().body("hello world")
            }
            GET("/hello/{name}") { request ->
                val name = request.pathVariable("name")
                ok().body("hello $name!!!!!!")
            }
            POST("/hello") { request ->
                val person = request.body<PersonDto>()
                val result = PersonValidator(person)
                PersonMapper.map(Person("Markus"))
                if (result.isValid)
                    ok().body(GreetingDto(greetingService.createGreeting(person.name)))
                else {
                    badRequest().body(result.errors.associate { it.dataPath to it.message })
                }
            }
        }
    }
})


class GreetingService {
    fun createGreeting(name: String): String {
        return "hello $name"
    }
}

data class Person(val name: String)
data class PersonDto(val name: String)

object PersonMapper : ObjectMappie<Person, PersonDto>() {
    override fun map(from: Person): PersonDto = mapping {
        to::name fromProperty from::name transform { it.uppercase() }
    }
}

val PersonValidator = Validation<PersonDto> {
    PersonDto::name {
        minLength(2) hint "Name must be at least 2 characters long"
        maxLength(5) hint "Name must be at least 1 characters"
    }
}

data class GreetingDto(val greeting: String)

class OtherService(val personService: PeronService) {}

interface PeronService {
    fun getPersonName(): String
}

class PersonServiceImpl : PeronService {
    override fun getPersonName(): String {
        return "Markus"
    }

}

