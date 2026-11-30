import { isEmailValido, mascararEmail } from './ui-input';

describe('ui-input helpers', () => {
  it('deve remover espaços e normalizar caixa do e-mail', () => {
    expect(mascararEmail('  Aluno.Teste @Uni.EDU  ')).toBe('aluno.teste@uni.edu');
  });

  it('deve validar formato de e-mail corretamente', () => {
    expect(isEmailValido('aluno@uni.edu')).toBe(true);
    expect(isEmailValido('invalido@')).toBe(false);
    expect(isEmailValido('sem-arroba.com')).toBe(false);
  });
});
