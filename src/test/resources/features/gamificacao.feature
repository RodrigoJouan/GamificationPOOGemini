# language: pt
Funcionalidade: Gamificação para Engajamento de Educação Continuada
  Como uma plataforma de cursos
  Quero recompensar alunos engajados
  Para aumentar a retenção e a educação continuada

  Cenário: Aluno conclui curso com nota acima de 7 e ganha 3 cursos extras
    Dado um aluno cadastrado no plano "BASICO"
    E o aluno está matriculado em um curso "Java"
    Quando o aluno conclui o curso com nota 8.5
    Então o aluno deve ter 1 curso concluído
    E o aluno deve ter 3 cursos extras disponíveis

  Cenário: Aluno é promovido para Premium ao concluir 12 cursos
    Dado um aluno cadastrado no plano "BASICO" com 11 cursos concluídos
    E o aluno está matriculado em um curso "Spring Boot"
    Quando o aluno conclui o curso com nota 9.0
    Então o plano do aluno deve ser "PREMIUM"
    E o aluno deve ter 3 moedas
