import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  ElementRef,
  effect,
  inject,
  input,
  output,
  viewChild,
} from '@angular/core';
import * as d3 from 'd3';

import { A11yStore } from '../../../../core/a11y/a11y.store';
import { Aresta, Disciplina } from '../../../../core/models/api.models';
import { calcularLayoutGrafo } from '../../layout/calcular-layout-grafo';

@Component({
  selector: 'app-grafo-mapa',
  template: `
    <div class="mapa">
      <div class="mapa__controls" aria-label="Controles de zoom do grafo">
        <button type="button" (click)="zoomIn()" aria-label="Aumentar zoom">+</button>
        <button type="button" (click)="zoomOut()" aria-label="Diminuir zoom">−</button>
        <button type="button" (click)="resetZoom()" aria-label="Resetar zoom">Resetar</button>
      </div>
      <svg #svgEl class="mapa__svg" role="img" aria-label="Grafo curricular interativo"></svg>
    </div>
  `,
  styleUrl: './grafo-mapa.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class GrafoMapaComponent {
  readonly disciplinas = input.required<Disciplina[]>();
  readonly arestas = input.required<Aresta[]>();
  readonly caminhoCriticoIds = input<number[]>([]);
  readonly rotaDestacada = input<number[]>([]);
  readonly concluidasIds = input<number[]>([]);
  readonly ofertadasIds = input<number[]>([]);
  readonly selecionadaId = input<number | null>(null);
  readonly animar = input(true);
  readonly animarRota = input(false);

  readonly disciplinaSelecionada = output<Disciplina>();
  readonly resetado = output<void>();

  private readonly svgRef = viewChild<ElementRef<SVGSVGElement>>('svgEl');
  private readonly destroyRef = inject(DestroyRef);
  private readonly a11y = inject(A11yStore);
  private timers: ReturnType<typeof setTimeout>[] = [];
  private lastSignature = '';
  private zoomBehavior: d3.ZoomBehavior<SVGSVGElement, unknown> | null = null;

  constructor() {
    effect(() => {
      const svgRef = this.svgRef();
      if (!svgRef) {
        return;
      }

      const disciplinas = this.disciplinas();
      const arestas = this.arestas();
      const criticos = this.caminhoCriticoIds();
      const rota = this.rotaDestacada();
      const concluidas = this.concluidasIds();
      const ofertadas = this.ofertadasIds();
      const selecionada = this.selecionadaId();
      const semMovimento = this.a11y.reduceMotion();
      const animar = this.animar() && !semMovimento;
      const animarRota = this.animarRota() && !semMovimento;
      const temaA11y = this.a11y.signature();

      const signature = [
        disciplinas.map((d) => d.id).join(','),
        arestas.map((a) => `${a.preRequisitoId}->${a.disciplinaId}`).join(','),
        criticos.join(','),
        rota.join(','),
        concluidas.join(','),
        ofertadas.join(','),
        String(animarRota),
        temaA11y,
      ].join('|');

      const estruturaMudou = signature !== this.lastSignature;
      this.lastSignature = signature;

      this.limparTimers();
      this.desenhar(
        svgRef.nativeElement,
        disciplinas,
        arestas,
        new Set(criticos),
        rota,
        new Set(concluidas),
        new Set(ofertadas),
        selecionada,
        animar && estruturaMudou && !animarRota,
        animarRota && rota.length > 0 && estruturaMudou,
      );
    });

    this.destroyRef.onDestroy(() => this.limparTimers());
  }

  zoomIn(): void {
    this.aplicarZoomScale(1.2);
  }

  zoomOut(): void {
    this.aplicarZoomScale(0.84);
  }

  resetZoom(): void {
    this.resetado.emit();
    const svgEl = this.svgRef()?.nativeElement;
    if (!svgEl || !this.zoomBehavior) {
      return;
    }
    d3.select(svgEl).transition().duration(250).call(this.zoomBehavior.transform, d3.zoomIdentity);
  }

  private aplicarZoomScale(factor: number): void {
    const svgEl = this.svgRef()?.nativeElement;
    if (!svgEl || !this.zoomBehavior) {
      return;
    }
    d3.select(svgEl).transition().duration(200).call(this.zoomBehavior.scaleBy, factor);
  }

  private limparTimers(): void {
    for (const timer of this.timers) {
      clearTimeout(timer);
    }
    this.timers = [];
  }

  private agendar(fn: () => void, ms: number): void {
    this.timers.push(setTimeout(fn, ms));
  }

  private desenhar(
    svgEl: SVGSVGElement,
    disciplinas: Disciplina[],
    arestas: Aresta[],
    criticos: Set<number>,
    rotaOrdem: number[],
    concluidas: Set<number>,
    ofertadas: Set<number>,
    selecionada: number | null,
    animarGrafo: boolean,
    animarRota: boolean,
  ): void {
    const svg = d3.select(svgEl);
    svg.selectAll('*').remove();

    if (disciplinas.length === 0) {
      svg.attr('viewBox', '0 0 400 200');
      return;
    }

    const layout = calcularLayoutGrafo(disciplinas, {
      columnWidth: 200,
      rowHeight: 118,
      paddingX: 72,
      paddingY: 56,
    });
    const byId = new Map(layout.map((p) => [p.id, p]));
    const rota = new Set(rotaOrdem);

    const maxX = Math.max(...layout.map((p) => p.x)) + 140;
    const maxY = Math.max(...layout.map((p) => p.y)) + 96;
    const width = Math.max(maxX, 720);
    const height = Math.max(maxY, 400);

    svg.attr('viewBox', `0 0 ${width} ${height}`).attr('width', '100%').attr('height', height);

    const styles = getComputedStyle(document.documentElement);
    const colorAccent = styles.getPropertyValue('--color-accent').trim() || '#ff6b00';
    const colorSecondary = styles.getPropertyValue('--color-secondary').trim() || '#1e3a5f';
    const colorBorder = styles.getPropertyValue('--color-border').trim() || '#d9e2ec';
    const colorInk = styles.getPropertyValue('--color-ink').trim() || '#0a1f3d';
    const colorWarn = styles.getPropertyValue('--color-warn').trim() || '#ff6b00';
    const colorDone = '#94a3b8';
    const colorOferta = styles.getPropertyValue('--color-success').trim() || '#0f766e';

    const gViewport = svg.append('g').attr('class', 'viewport');

    this.zoomBehavior = d3
      .zoom<SVGSVGElement, unknown>()
      .scaleExtent([0.55, 2.2])
      .on('zoom', (event: d3.D3ZoomEvent<SVGSVGElement, unknown>) => {
        gViewport.attr('transform', event.transform.toString());
      });
    svg.call(this.zoomBehavior);

    const semestres = [...new Set(disciplinas.map((d) => d.semestreSugerido))].sort((a, b) => a - b);
    const bg = gViewport.append('g').attr('class', 'bg');
    semestres.forEach((sem, i) => {
      bg.append('rect')
        .attr('x', 72 + i * 200 - 70)
        .attr('y', 16)
        .attr('width', 160)
        .attr('height', height - 32)
        .attr('rx', 18)
        .attr('fill', i % 2 === 0 ? 'rgba(30, 39, 97, 0.03)' : 'rgba(26, 122, 138, 0.04)');
      bg.append('text')
        .attr('x', 72 + i * 200)
        .attr('y', 40)
        .attr('text-anchor', 'middle')
        .attr('fill', colorInk)
        .attr('opacity', 0.35)
        .attr('font-size', '11px')
        .attr('font-weight', '700')
        .text(`S${sem}`);
    });

    const g = gViewport.append('g').attr('class', 'graph');
    const defs = svg.append('defs');

    const addMarker = (id: string, fill: string) => {
      defs
        .append('marker')
        .attr('id', id)
        .attr('viewBox', '0 -5 10 10')
        .attr('refX', 22)
        .attr('refY', 0)
        .attr('markerWidth', 7)
        .attr('markerHeight', 7)
        .attr('orient', 'auto')
        .append('path')
        .attr('d', 'M0,-5L10,0L0,5')
        .attr('fill', fill);
    };
    addMarker('arrow', colorBorder);
    addMarker('arrow-rota', colorWarn);
    addMarker('arrow-critico', colorAccent);

    const arestasValidas = arestas.filter(
      (a) => byId.has(a.preRequisitoId) && byId.has(a.disciplinaId),
    );

    const esconderInicial = animarGrafo;
    const edgeSel = g
      .selectAll('path.edge')
      .data(arestasValidas)
      .enter()
      .append('path')
      .attr('class', 'edge')
      .attr('d', (a) => {
        const s = byId.get(a.preRequisitoId)!;
        const t = byId.get(a.disciplinaId)!;
        const mx = (s.x + t.x) / 2;
        return `M${s.x},${s.y} Q${mx},${s.y} ${t.x},${t.y}`;
      })
      .attr('fill', 'none')
      .attr('stroke', colorBorder)
      .attr('stroke-width', 1.6)
      .attr('marker-end', 'url(#arrow)')
      .attr('opacity', esconderInicial ? 0 : 0.85);

    const nodes = g
      .selectAll('g.node')
      .data(disciplinas)
      .enter()
      .append('g')
      .attr('class', 'node')
      .attr('tabindex', 0)
      .attr('role', 'button')
      .attr('aria-label', (d) => {
        const status: string[] = [];
        if (concluidas.has(d.id)) {
          status.push('Concluída');
        } else {
          const posRota = rotaOrdem.indexOf(d.id);
          if (posRota !== -1) {
            status.push(`Etapa ${posRota + 1} do trajeto recomendado`);
          }
          if (ofertadas.has(d.id)) {
            status.push('Ofertada no semestre');
          }
          if (status.length === 0) {
            status.push('Pendente');
          }
        }
        return `${d.nome}, ${d.semestreSugerido}º semestre, ${d.cargaHoraria} horas — ${status.join(', ')}`;
      })
      .attr('transform', (d) => {
        const p = byId.get(d.id)!;
        return `translate(${p.x},${p.y})`;
      })
      .style('cursor', 'pointer')
      .attr('opacity', esconderInicial ? 0 : 1)
      .on('click', (_event, d) => this.disciplinaSelecionada.emit(d))
      .on('keydown', (event: KeyboardEvent, d) => {
        if (event.key === 'Enter' || event.key === ' ') {
          event.preventDefault();
          this.disciplinaSelecionada.emit(d);
        }
      });

    nodes
      .append('circle')
      .attr('class', 'node-halo')
      .attr('r', 26)
      .attr('fill', 'none')
      .attr('stroke', colorOferta)
      .attr('stroke-width', 2)
      .attr('stroke-dasharray', '4 3')
      .attr('opacity', (d) => (ofertadas.has(d.id) && !concluidas.has(d.id) ? 0.95 : 0));

    nodes
      .append('circle')
      .attr('class', 'node-body')
      .attr('r', esconderInicial ? 0 : 20)
      .attr('fill', colorSecondary)
      .attr('stroke', '#ffffff')
      .attr('stroke-width', 2.5)
      .attr('filter', 'drop-shadow(0 2px 4px rgba(10,31,61,0.14))');

    nodes
      .append('text')
      .attr('class', 'node-label')
      .attr('text-anchor', 'middle')
      .attr('y', 38)
      .attr('fill', colorInk)
      .attr('font-size', '11px')
      .attr('font-weight', '600')
      .attr('opacity', esconderInicial ? 0 : 0.92)
      .each(function (d) {
        const el = d3.select(this);
        const words = d.nome.split(/\s+/);
        const lines: string[] = [];
        let line = '';
        for (const w of words) {
          const next = line ? `${line} ${w}` : w;
          if (next.length > 16 && line) {
            lines.push(line);
            line = w;
          } else {
            line = next;
          }
        }
        if (line) {
          lines.push(line);
        }
        lines.slice(0, 2).forEach((l, i) => {
          el.append('tspan').attr('x', 0).attr('dy', i === 0 ? 0 : '1.1em').text(l);
        });
      });

    const isArestaRota = (a: Aresta, ateIndice: number): boolean => {
      for (let i = 0; i < ateIndice; i++) {
        if (rotaOrdem[i] === a.preRequisitoId && rotaOrdem[i + 1] === a.disciplinaId) {
          return true;
        }
      }
      return false;
    };

    const isArestaCritica = (a: Aresta): boolean =>
      criticos.has(a.preRequisitoId) && criticos.has(a.disciplinaId);

    const corNo = (d: Disciplina): string => {
      if (concluidas.has(d.id)) {
        return colorDone;
      }
      if (rota.has(d.id)) {
        return colorWarn;
      }
      if (criticos.has(d.id)) {
        return colorAccent;
      }
      if (ofertadas.has(d.id)) {
        return colorOferta;
      }
      return colorSecondary;
    };

    const corAresta = (a: Aresta): string => {
      if (concluidas.has(a.preRequisitoId) && concluidas.has(a.disciplinaId)) {
        return '#cbd5e1';
      }
      if (rota.has(a.preRequisitoId) && rota.has(a.disciplinaId) && isArestaRota(a, rotaOrdem.length - 1)) {
        return colorWarn;
      }
      if (isArestaCritica(a)) {
        return colorAccent;
      }
      return colorBorder;
    };

    const markerAresta = (a: Aresta): string => {
      const stroke = corAresta(a);
      if (stroke === colorWarn) {
        return 'url(#arrow-rota)';
      }
      if (stroke === colorAccent) {
        return 'url(#arrow-critico)';
      }
      return 'url(#arrow)';
    };

    const larguraAresta = (a: Aresta): number => {
      const stroke = corAresta(a);
      return stroke === colorWarn || stroke === colorAccent ? 3.4 : 1.6;
    };

    const pintarNo = (id: number, destaque: boolean) => {
      nodes
        .filter((d) => d.id === id)
        .select('circle.node-body')
        .transition()
        .duration(300)
        .attr('fill', destaque ? colorWarn : corNo(disciplinas.find((x) => x.id === id)!))
        .attr('r', selecionada === id ? 24 : destaque ? 22 : 20)
        .attr('stroke', selecionada === id ? colorInk : '#ffffff')
        .attr('stroke-width', selecionada === id ? 3 : 2.5);
    };

    const pintarAresta = (from: number, to: number) => {
      edgeSel
        .filter((a) => a.preRequisitoId === from && a.disciplinaId === to)
        .transition()
        .duration(360)
        .attr('stroke', colorWarn)
        .attr('stroke-width', 3.4)
        .attr('marker-end', 'url(#arrow-rota)')
        .attr('opacity', 1);
    };

    const aplicarEstadoFinal = (): void => {
      nodes.attr('opacity', (d) => (concluidas.has(d.id) ? 0.72 : 1));
      nodes
        .select('circle.node-body')
        .attr('r', (d) => (selecionada === d.id ? 24 : 20))
        .attr('fill', (d) => corNo(d))
        .attr('stroke', (d) => (selecionada === d.id ? colorInk : '#ffffff'))
        .attr('stroke-width', (d) => (selecionada === d.id ? 3 : 2.5));
      nodes
        .select('circle.node-halo')
        .attr('opacity', (d) => (ofertadas.has(d.id) && !concluidas.has(d.id) ? 0.95 : 0));
      nodes.selectAll('text').attr('opacity', 1);
      edgeSel
        .attr('opacity', (a) =>
          concluidas.has(a.preRequisitoId) && concluidas.has(a.disciplinaId) ? 0.35 : 0.9,
        )
        .attr('stroke', (a) => corAresta(a))
        .attr('stroke-width', (a) => larguraAresta(a))
        .attr('marker-end', (a) => markerAresta(a));
    };

    if (animarRota) {
      nodes.attr('opacity', (d) => (concluidas.has(d.id) ? 0.72 : 1));
      nodes.select('circle.node-body').attr('r', 20).attr('fill', (d) => corNo(d));
      nodes
        .select('circle.node-halo')
        .attr('opacity', (d) => (ofertadas.has(d.id) && !concluidas.has(d.id) ? 0.95 : 0));
      nodes.selectAll('text').attr('opacity', 1);
      edgeSel
        .attr('opacity', 0.85)
        .attr('stroke', colorBorder)
        .attr('stroke-width', 1.6)
        .attr('marker-end', 'url(#arrow)');

      edgeSel
        .filter((a) => isArestaCritica(a))
        .attr('stroke', colorAccent)
        .attr('stroke-width', 3)
        .attr('marker-end', 'url(#arrow-critico)');
      nodes
        .filter((d) => criticos.has(d.id) && !concluidas.has(d.id))
        .select('circle.node-body')
        .attr('fill', colorAccent);

      const passoMs = 420;
      rotaOrdem.forEach((id, i) => {
        this.agendar(() => pintarNo(id, true), i * passoMs);
        if (i < rotaOrdem.length - 1) {
          const next = rotaOrdem[i + 1]!;
          this.agendar(() => pintarAresta(id, next), i * passoMs + 180);
        }
      });
      return;
    }

    if (!animarGrafo) {
      aplicarEstadoFinal();
      return;
    }

    const porSemestre = new Map<number, Disciplina[]>();
    for (const d of disciplinas) {
      const lista = porSemestre.get(d.semestreSugerido) ?? [];
      lista.push(d);
      porSemestre.set(d.semestreSugerido, lista);
    }
    const delayColuna = 300;

    semestres.forEach((sem, i) => {
      const ids = new Set((porSemestre.get(sem) ?? []).map((d) => d.id));
      this.agendar(() => {
        nodes
          .filter((d) => ids.has(d.id))
          .transition()
          .duration(360)
          .attr('opacity', (d) => (concluidas.has(d.id) ? 0.72 : 1))
          .select('circle.node-body')
          .attr('r', 20)
          .attr('fill', (d) => corNo(d));

        nodes
          .filter((d) => ids.has(d.id))
          .selectAll('text')
          .transition()
          .duration(260)
          .attr('opacity', 1);

        nodes
          .filter((d) => ids.has(d.id))
          .select('circle.node-halo')
          .transition()
          .duration(260)
          .attr('opacity', (d) => (ofertadas.has(d.id) && !concluidas.has(d.id) ? 0.95 : 0));
      }, i * delayColuna);
    });

    const tArestas = semestres.length * delayColuna + 90;
    this.agendar(() => {
      edgeSel.transition().duration(420).attr('opacity', 0.9);
    }, tArestas);

    this.agendar(() => aplicarEstadoFinal(), tArestas + 420);
  }
}
