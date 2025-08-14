import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { CategoryEntityService } from '../service/category-entity.service';
import { ICategoryEntity } from '../category-entity.model';
import { CategoryEntityFormService } from './category-entity-form.service';

import { CategoryEntityUpdateComponent } from './category-entity-update.component';

describe('CategoryEntity Management Update Component', () => {
  let comp: CategoryEntityUpdateComponent;
  let fixture: ComponentFixture<CategoryEntityUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let categoryEntityFormService: CategoryEntityFormService;
  let categoryEntityService: CategoryEntityService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [CategoryEntityUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(CategoryEntityUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(CategoryEntityUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    categoryEntityFormService = TestBed.inject(CategoryEntityFormService);
    categoryEntityService = TestBed.inject(CategoryEntityService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const categoryEntity: ICategoryEntity = { id: 17885 };

      activatedRoute.data = of({ categoryEntity });
      comp.ngOnInit();

      expect(comp.categoryEntity).toEqual(categoryEntity);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICategoryEntity>>();
      const categoryEntity = { id: 24606 };
      jest.spyOn(categoryEntityFormService, 'getCategoryEntity').mockReturnValue(categoryEntity);
      jest.spyOn(categoryEntityService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ categoryEntity });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: categoryEntity }));
      saveSubject.complete();

      // THEN
      expect(categoryEntityFormService.getCategoryEntity).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(categoryEntityService.update).toHaveBeenCalledWith(expect.objectContaining(categoryEntity));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICategoryEntity>>();
      const categoryEntity = { id: 24606 };
      jest.spyOn(categoryEntityFormService, 'getCategoryEntity').mockReturnValue({ id: null });
      jest.spyOn(categoryEntityService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ categoryEntity: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: categoryEntity }));
      saveSubject.complete();

      // THEN
      expect(categoryEntityFormService.getCategoryEntity).toHaveBeenCalled();
      expect(categoryEntityService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICategoryEntity>>();
      const categoryEntity = { id: 24606 };
      jest.spyOn(categoryEntityService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ categoryEntity });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(categoryEntityService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
